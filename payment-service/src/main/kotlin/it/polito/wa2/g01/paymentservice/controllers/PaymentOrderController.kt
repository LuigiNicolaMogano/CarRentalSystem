package it.polito.wa2.g01.paymentservice.controllers

import it.polito.wa2.g01.paymentservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.paymentservice.dtos.PaymentOrderResponseDTO
import it.polito.wa2.g01.paymentservice.services.PaymentOrderService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.services.PayPalOutboxService
import jakarta.validation.Valid
import it.polito.wa2.g01.paymentservice.utils.parseSort
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.math.BigDecimal
import java.net.URI


@RestController
@RequestMapping("/api/v1/orders")
@Tag(name="Payment orders", description = "Endpoints for managing payment orders")
class PaymentOrderController(
    private val paymentOrderService: PaymentOrderService,
    private val payPalOutboxService: PayPalOutboxService,
    @Value("\${app.frontend.base-url}")
    private var frontendBaseUrl: String,
) {

    private val logger = LoggerFactory.getLogger(PaymentOrderController::class.java)


    @Operation(
        summary = "Create a new payment order",
        description = "Creates a new payment order for the given reservation")
    @ApiResponses(value  = [
            ApiResponse(responseCode = "201", description = "Payment order created successfully",
                content = [Content(schema = Schema(implementation = PaymentOrderResponseDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid request body",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
                )]
            ),
        ])
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('service_account_reservation')")
    fun createPaymentOrder(
        @RequestBody @Valid paymentOrderDTO: CreatePaymentOrderDTO
    ): ResponseEntity<PaymentOrderResponseDTO> {
        logger.info("[createPaymentOrder] Creating a new payment order for reservationId={}, customerId={}", paymentOrderDTO.reservationId, paymentOrderDTO.customerId)

        val createdPaymentOrder = paymentOrderService.createPaymentOrder(paymentOrderDTO)

        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("{id}")
            .buildAndExpand(createdPaymentOrder.id)
            .toUri()

        logger.info("[createPaymentOrder] Payment order created with ID={}", createdPaymentOrder.id)
        return ResponseEntity.created(location).body(createdPaymentOrder)
    }


    // Payment order from PENDING -> PAID
    @Operation(
        summary = "Capture a payment order",
        description = "Captures a payment order with the given paypal token and payer ID")
    @GetMapping("/paypal/return")
    //@PreAuthorize("hasRole('CUSTOMER')")
    fun capturePaypalOrder(
        @RequestParam("token") token: String,
        @RequestParam("PayerID") payerId: String
    ): ResponseEntity<Void> {
        logger.info("[capturePaypalOrder] Creating an event for paypal order with token={} and payerId={}", token, payerId)
        payPalOutboxService.createPayPalCaptureEvent(token, payerId)

        logger.info("[capturePaypalOrder] Changing payment order status from PENDING to PAID")
        paymentOrderService.changeOrderStatus(token, OrderStatus.PAID)

        return ResponseEntity.status(HttpStatus.FOUND)
            .location(URI.create("${frontendBaseUrl}/payment/success"))
            .build()
    }


    @Operation(
        summary = "Cancel a payment order",
        description = "Cancels a payment order with the given ID")
    @GetMapping("/paypal/cancel")
    //@PreAuthorize("hasRole('CUSTOMER')")
    fun cancelPayPalOrder(
        @RequestParam("token") token: String,
        response: HttpServletResponse
    ): ResponseEntity<Void> {
        logger.info("[cancelPayPalOrder] Changing Payment order status in CANCELLED")
        paymentOrderService.changeOrderStatus(token, OrderStatus.CANCELLED)

        return ResponseEntity.status(HttpStatus.FOUND)
            .location(URI.create("${frontendBaseUrl}/payment/cancel"))
            .build()
    }



    @Operation(
        summary = "Get a payment order by ID",
        description = "Returns a payment order by its ID")
        @ApiResponses(value  = [
            ApiResponse(
                responseCode = "200",
                description = "Payment order retrieved successfully",
                content = [Content(schema = Schema(implementation = PaymentOrderResponseDTO::class))]
            ),
            ApiResponse(responseCode = "404", description = "Payment order not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
                )]
            ),
        ])
    @GetMapping("/{paymentOrderId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MANAGER')")
    fun getPaymentOrderById(
        @PathVariable paymentOrderId: Long
    ): ResponseEntity<PaymentOrderResponseDTO> {
        logger.info("[getPaymentOrderById] Fetching payment order with ID={}", paymentOrderId)
        return ResponseEntity.ok(paymentOrderService.getPaymentOrderById(paymentOrderId))
    }


    @Operation(
        summary="Get all payment orders",
        description="Returns all payment orders")
        @ApiResponses(value =[
            ApiResponse(
                responseCode="200",
                description="Payment orders retrieved successfully",
                content=[Content(schema=Schema(implementation=PaymentOrderResponseDTO::class))]
            ),
            ApiResponse(responseCode="404", description="No payment orders found",
                content=[Content(
                    mediaType="application/problem+json",
                    schema=Schema(implementation=ProblemDetail::class)
                )])
        ]
    )
    @GetMapping("/")
    @PreAuthorize("hasRole('MANAGER') or hasRole('CUSTOMER') or hasRole('service_account_payment')")
    fun getAllPaymentOrders(
        @RequestParam(required = false) customerId: Long?,
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) amount: BigDecimal?,
        @RequestParam(required = false) reservationId: Long?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String
    ): Page<PaymentOrderResponseDTO> {

        if (customerId != null && customerId < 0) {
            logger.warn("[getAllPaymentOrders] Payment Order Controller: customerId must not be negative")
            throw IllegalArgumentException("customerId must not be negative")
        }

        if (reservationId != null && reservationId < 0) {
            logger.warn("[getAllPaymentOrders] Payment Order Controller: reservationId must not be negative")
            throw IllegalArgumentException("reservationId must not be negative")
        }
        if (amount != null && amount < BigDecimal.ZERO) {
            logger.warn("[getAllPaymentOrders] Payment Order Controller: Amount must not be negative")
            throw IllegalArgumentException("Amount must not be negative")
        }
        if (status != null && status.isBlank()) {
            logger.warn("[getAllPaymentOrders] Payment Order Controller: Status must not be blank")
            throw IllegalArgumentException("Status must not be blank")
        }

        val enumStatus = status?.let {
            try {
                OrderStatus.valueOf(it)
            } catch (e: IllegalArgumentException) {
                logger.warn("[getAllPaymentOrders] Payment Order controller: Invalid order status")
                throw IllegalArgumentException("Invalid order status: $it")
            }
        }

        if (page < 0) {
            logger.warn("[getAllPaymentOrders] Payment Order controller: Page index cannot be negative")
            throw IllegalArgumentException("Page index must be non-negative")
        }

        if (size <= 0) {
            logger.warn("[getAllPaymentOrders] Payment Order controller: Page size must be greater than zero")
            throw IllegalArgumentException("Page size must be greater than zero")
        }

        val (sortBy, direction) = parseSort(sort)

        val pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(direction, sortBy))

        return paymentOrderService.getAllPaymentOrders( customerId, amount, enumStatus, reservationId, pageable)

    }

}
