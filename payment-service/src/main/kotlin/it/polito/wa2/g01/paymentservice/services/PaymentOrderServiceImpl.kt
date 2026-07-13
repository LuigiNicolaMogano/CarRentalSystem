package it.polito.wa2.g01.paymentservice.services

import it.polito.wa2.g01.paymentservice.controllers.PayPalOrderErrorException
import it.polito.wa2.g01.paymentservice.controllers.PaymentOrderNotFoundException
import it.polito.wa2.g01.paymentservice.dtos.*
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.repositories.PaymentOrderRepository
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal

@Service
@Primary
@Transactional
@Validated
class PaymentOrderServiceImpl(
    private val paymentOrderRepository: PaymentOrderRepository,
    private val paypalService: PayPalService
): PaymentOrderService {

    private val logger = LoggerFactory.getLogger(PaymentOrderServiceImpl::class.java)


    // Creating a payment order PART 1: handling only paypal request
    //Payment order from CREATED -> PENDING
    @Transactional
    override fun createPaymentOrder(request: CreatePaymentOrderDTO): PaymentOrderResponseDTO {
        // Create paypal order
        logger.info("[createPaymentOrder] Creating a PayPal order for amount: ${request.amount} ${request.currency}")
        val resultOrderPayPal = paypalService.createOrder(request.amount.toString())
            ?: run {
            logger.error("[createPaymentOrder] Error creating PayPal order for amount: ${request.amount}")
            throw PayPalOrderErrorException()
        }
        logger.info("[createPaymentOrder] Paypal order created successfully with ID: ${resultOrderPayPal.orderId}")

        // Create payment order
        return persistPaymentOrder(request, resultOrderPayPal)
    }

    // Creating a payment order PART 2: handling creation of payment order
    @Transactional
    fun persistPaymentOrder(request: CreatePaymentOrderDTO, resultOrderPayPal: PayPalOrderResponseDTO): PaymentOrderResponseDTO {
        logger.info("[persistPaymentOrder] Creating new payment order for reservation ID: ${request.reservationId}")
        val paymentOrder = request.toEntity()

        logger.info("[persistPaymentOrder] Updating payment order information with PayPal order ID: ${resultOrderPayPal.orderId} and approval URL: ${resultOrderPayPal.approvalUrl}")
        paymentOrder.paypalOrderId = resultOrderPayPal.orderId
        paymentOrder.approvalPaymentUrl = resultOrderPayPal.approvalUrl
        logger.info("[persistPaymentOrder] Changing payment order from status CREATED to PENDING")
        paymentOrder.status = OrderStatus.PENDING

        val saved = paymentOrderRepository.save(paymentOrder)
        logger.info("[persistPaymentOrder] Payment order created with ID ${saved.id} for reservation ID ${saved.id}")

        return saved.toDTO()
    }





    override fun getPaymentOrderById(paymentOrderId: Long): PaymentOrderResponseDTO {
        logger.info("Fetching payment order with ID: $paymentOrderId")

        val paymentOrder = paymentOrderRepository.findById(paymentOrderId).orElseThrow {
            logger.warn("[getPaymentOrderById] Payment order with ID: $paymentOrderId not found.")
            throw PaymentOrderNotFoundException(paymentOrderId)
        }

        logger.info("[getPaymentOrderById] Payment order ID $paymentOrderId for customer: ${paymentOrder.customerId}")
        return paymentOrder.toDTO()
    }


    @Transactional
    override fun changeOrderStatus(paypalID: String, status: OrderStatus) {
        logger.info("[changeOrderStatus] Fetching payment order with PayPal token={}", paypalID)
        val order = paymentOrderRepository.findByPaypalOrderId(paypalID) ?: throw IllegalStateException("Order not found")
        order.status = status


    }



    override fun getAllPaymentOrders(
        customerId: Long?,
        amount: BigDecimal?,
        status: OrderStatus?,
        reservationId: Long?,
        pageable: Pageable
    ): Page<PaymentOrderResponseDTO> {
        logger.info("[getAllPaymentOrders] Fetching all payment orders with filters: customerId=$customerId, amount=$amount, status=$status, reservationId=$reservationId")

        val paymentOrders = paymentOrderRepository.findAllWithFilters(customerId, amount, status, reservationId, pageable)
        logger.info("[getAllPaymentOrders] Fetched ${paymentOrders.totalElements} payment orders")

        return paymentOrders.map { it.toDTO() }
    }
}
