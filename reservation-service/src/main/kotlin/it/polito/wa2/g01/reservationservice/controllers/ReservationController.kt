package it.polito.wa2.g01.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.reservationservice.dtos.*
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import it.polito.wa2.g01.reservationservice.services.PaymentOrderService
import it.polito.wa2.g01.reservationservice.services.ReservationServiceImpl
import it.polito.wa2.g01.reservationservice.services.UserManagementService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.math.BigDecimal
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/v1/reservations")
@Tag(name="Reservations", description = "Endpoints for managing reservations")
class ReservationController(
    private val reservationService: ReservationServiceImpl,
    private val userManagementService: UserManagementService,
    private val paymentOrderService: PaymentOrderService
) {

    private val logger = LoggerFactory.getLogger(ReservationController::class.java)


    @Operation(
        summary = "Get all reservations",
        description = "Returns a list of all reservations, with optional filters by vehicle, status, and date range"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class)
                )]
            ),
        ApiResponse(responseCode = "400", description = "Invalid date range",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )])
    ])
    @GetMapping("/")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('service_account_reservation')")
    fun getAllReservations(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) vehicleId: Long?,
        @RequestParam(required = false) customerId: Long?,
        @RequestParam(required = false) status: ReservationStatus?,
        @RequestParam(required = false) startDate: LocalDateTime?,
        @RequestParam(required = false) endDate: LocalDateTime?
    ): Page<ReservationDTO> {

        logger.info("[getAllReservations] Request received with params: page={}, size={}, vehicleId={}, customerId={}, status={}, startDate={}, endDate={}", page, size, vehicleId, customerId, status, startDate, endDate)

        if (page < 0) {
            logger.warn("[getAllReservations] Reservation controller: Page index cannot be negative")
            throw IllegalArgumentException("Page index must be non-negative")
        }

        if (size <= 0) {
            logger.warn("[getAllReservations] Reservation controller: Page size must be greater than zero")
            throw IllegalArgumentException("Page size must be greater than zero")
        }

        val validStatuses = ReservationStatus.entries.map { it.name }
        if (status != null && status.name !in validStatuses) {
            logger.warn("[getAllReservations] Invalid reservation status: $status")
            throw IllegalArgumentException("Invalid reservation status: $status")
        }

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            logger.warn("[getAllReservations] Invalid date range: 'from' date is after 'to' date")
            throw IllegalArgumentException("The start date must be before or equal to the end date")
        }

        if (vehicleId != null && vehicleId <= 0) {
            logger.warn("[getAllReservations] Invalid vehicle ID: $vehicleId")
            throw IllegalArgumentException("Vehicle ID must be a positive number")
        }

        if (customerId != null && customerId <= 0) {
            logger.warn("[getAllReservations] Invalid customer ID: $customerId")
            throw IllegalArgumentException("Vehicle ID must be a positive number")
        }

        val pageable = PageRequest.of(page, size)
        return reservationService.getAllReservations(vehicleId, customerId, status, startDate, endDate, pageable)
    }






    @Operation(
        summary = "Get a reservation by ID",
        description = "Returns details of a reservation"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Reservation retrieved successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid reservation ID",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )]),
        ApiResponse(responseCode = "404", description = "Reservation not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )])
    ])
    @GetMapping("/{reservationId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER') or hasRole('service_account_reservation')")
    fun getReservationById(@PathVariable reservationId: Long): ReservationDTO {

        logger.info("[getReservationById] Fetching reservation with ID={}", reservationId)
        if (reservationId <= 0) {
            logger.warn("[getReservationById] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        return reservationService.getReservationById(reservationId)
    }





    @Operation(
        summary = "Get reservations by customer ID",
        description = "Returns details a list of reservations of a specific customer"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid customer ID",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )]),
        ApiResponse(responseCode = "404", description = "Customer not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )]),
        ApiResponse(responseCode = "403", description = "User is not a customer",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )])
    ])
    @GetMapping("/customers/{customerId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER')")
    fun getReservationsByCustomerId(
        @PathVariable customerId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
    ): Page<ReservationDTO> {

        logger.info("[getReservationsByCustomerId] Fetching reservations for customerId={}", customerId)
        if (customerId <= 0) {
            logger.warn("[getReservationsByCustomerId] Invalid customer ID: $customerId")
            throw IllegalArgumentException("Customer ID must be positive")
        }

        if (page < 0) {
            logger.warn("[getReservationsByCustomerId] Reservation controller: Page index cannot be negative")
            throw IllegalArgumentException("Page index must be non-negative")
        }

        if (size <= 0) {
            logger.warn("[getReservationsByCustomerId] Reservation controller: Page size must be greater than zero")
            throw IllegalArgumentException("Page size must be greater than zero")
        }

        val role = userManagementService.getUserRoleById(customerId)

        if(role != "CUSTOMER" && role != "STAFF" && role != "FLEET_MANAGER" && role != "MANAGER") {
            logger.warn("[getReservationsByCustomerId] User with ID: $customerId is not a customer or staff")
            throw UserNotFoundException(customerId)

        }

        if (role != "CUSTOMER") {
            logger.warn("[getReservationsByCustomerId] Customer with ID: $customerId is not a customer")
            throw NotACustomerException(customerId)
        }

        val pageable = PageRequest.of(page, size)
        return reservationService.getReservationsByCustomerId(customerId, pageable)
    }





    @Operation(
        summary = "Create a new reservation",
        description = "Adds a reservation to the system")
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Reservation created successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        )
    ])
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    fun createReservation(@Valid @RequestBody reservationDTO: ReservationCreateDTO): ResponseEntity<ReservationDTO> {

        if (reservationDTO.startDate.isAfter(reservationDTO.endDate)) {
            logger.warn("[createReservation] Reservation controller: Wrong date range")
            throw IllegalArgumentException("Start date must be before end date")
        }

        if (reservationDTO.startDate.isBefore(LocalDateTime.now())) {
            logger.warn("[createReservation] Reservation controller: Start date is in the past")
            throw IllegalArgumentException("Start date cannot be in the past")
        }

        logger.info("[createReservation] Creating a new reservation for customerId={}, vehicleId={}", reservationDTO.customerId, reservationDTO.vehicleId)
        val createdReservation = reservationService.createReservation(reservationDTO)

        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("{id}")
            .buildAndExpand(createdReservation.id)
            .toUri()

        logger.info("[createReservation] Reservation created with ID={}", createdReservation.id)
        return ResponseEntity.created(location).body(createdReservation)
    }




    @Operation(
        summary = "Create a PayPal order for a reservation",
        description = "Initiates a PayPal payment order for an existing reservation and returns the order details."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "PayPal order successfully created",
                content = [Content(schema = Schema(implementation = PayPalOrderResponseDTO::class))]),
            ApiResponse(responseCode = "404", description = "Reservation not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation =ProblemDetail::class)
                )]
            ),
            ApiResponse(responseCode = "400", description = "Invalid reservation data for payment",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation =ProblemDetail::class)
                )]
            ),
            ApiResponse(responseCode = "409", description = "Reservation status not valid for payment",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation =ProblemDetail::class)
                )]
            ),
            ApiResponse(responseCode = "500", description = "Failed to create PayPal order",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation =ProblemDetail::class)
                )]
            )
        ]
    )
    @PostMapping("/{reservationId}/pay")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun payReservation(
        @PathVariable reservationId: Long,
        @Valid @RequestBody paymentOrderDTO: CreatePaymentOrderDTO
        ): ResponseEntity<PaymentOrderResponseDTO> {
        logger.warn("[payReservation] Reservation controller: Starting payment process for reservation ID={}", reservationId)
        val reservation = reservationService.getReservationById(reservationId)

        // The payment happens only if the reservation is in the RETURNED state (after the customer returns the vehicle)
        if (reservation.status != ReservationStatus.RETURNED) {
            logger.warn("[payReservation] Reservation controller: Wrong Reservation status")
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }

        if (paymentOrderDTO.amount <= BigDecimal.ZERO) {
            logger.warn("[payReservation] Reservation controller: Wrong total price")
            return ResponseEntity.badRequest().build()
        }

        return try {
            logger.warn("[payReservation] Reservation controller: Creating Payment order and PayPal order")
            val order = paymentOrderService.createPaymentOrder(paymentOrderDTO)
            if (order != null) {
                logger.warn("[payReservation] Reservation controller: Paypal order created successfully")
                ResponseEntity.ok(order)
            }else{
                logger.warn("[payReservation] Reservation controller: Server error")
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
            }
        } catch (e: Exception) {
            logger.warn("[payReservation] Reservation controller: Internal server error")
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }



    @Operation(
        summary = "Update the reservation as paid",
        description = "Updates an existing reservation given its id setting it as paid")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Reservation updated successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Reservation not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
    ])
    @PutMapping("/{reservationId}/paid")
    fun setPaidReservation(@PathVariable reservationId: Long): ResponseEntity<ReservationDTO> {

        logger.info("[setPaidReservation] Updating reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[setPaidReservation] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        val updatedReservation = reservationService.setPaidReservation(reservationId)
        logger.info("[setPaidReservation] Reservation ID={} updated successfully", reservationId)
        return ResponseEntity.ok().body(updatedReservation)
    }



    /*@Operation(
        summary = "Mark reservation with delay",
        description = "set a reservation with delay for the vehicle"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Reservation marked with delay", content = [Content(mediaType = "application/json", schema = Schema(implementation = ReservationDTO::class))]),
        ApiResponse(responseCode = "404", description = "Reservation not found", content = [Content(mediaType = "application/problem+json", schema = Schema(implementation = ProblemDetail::class))]),
        ApiResponse(responseCode = "400", description = "Invalid reservation status or ID", content = [Content(mediaType = "application/problem+json", schema = Schema(implementation = ProblemDetail::class))])
    ])
    
    @PostMapping("/{reservationId}/start-delayed")
    @PreAuthorize("hasRole('STAFF')")
    fun setDelay(@PathVariable reservationId: Long, delayMinutes: Long): ResponseEntity<MutableList<ReservationDTO>> {
        logger.info("[startVehicleWithDelay]  vehicle with delay for reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[startVehicleWithDelay] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        try {
            val updatedReservations = reservationService.createDelay(reservationId, delayMinutes)
            return ResponseEntity.ok().body(updatedReservations)

        } catch (e: ReservationNotFoundException) {
            logger.error("[startVehicleWithDelay] Reservation not found for ID: $reservationId")
            throw e
        } catch (e: ReservationStatusException) {
            logger.error("[startVehicleWithDelay] Reservation ID: $reservationId is in an invalid state for delayed start")
            throw e
        }
    }
    */




    @Operation(
        summary = "Update an existing reservation",
        description = "Updates the details of an existing reservation given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Reservation updated successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Reservation not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
    ])
    @PutMapping("/{reservationId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun updateReservation(@PathVariable reservationId: Long, @Valid @RequestBody reservationDTO: ReservationUpdateDTO): ResponseEntity<ReservationDTO> {

        logger.info("[updateReservation] Updating reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[updateReservation] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        if (reservationDTO.startDate.isAfter(reservationDTO.endDate)) {
            logger.warn("[updateReservation] Reservation controller: Wrong date range")
            throw IllegalArgumentException("Start date must be before end date")
        }

        if (reservationDTO.startDate.isBefore(LocalDateTime.now())) {
            logger.warn("[updateReservation] Reservation controller: Start date is in the past")
            throw IllegalArgumentException("Start date cannot be in the past")
        }

        val updatedReservation = reservationService.updateReservation(reservationId, reservationDTO)
        logger.info("[updateReservation] Reservation ID={} updated successfully", reservationId)
        return ResponseEntity.ok().body(updatedReservation)
    }




    @Operation(
        summary = "Delete a reservation",
        description = "Removes a reservation from the system given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Reservation deleted successfully"),
        ApiResponse(responseCode = "404", description = "Reservation not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid Reservation Id",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
    ])
    @DeleteMapping("/{reservationId}")
    @PreAuthorize("hasRole('MANAGER')")
    fun deleteReservation(@PathVariable reservationId: Long): ResponseEntity<Map<String, String>> {
        logger.info("[deleteReservation] Request to delete reservation ID={}", reservationId)
        if (reservationId <= 0) {
            logger.warn("[deleteReservation] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        reservationService.deleteReservation(reservationId)
        logger.info("[deleteReservation] Reservation with ID: $reservationId has been successfully deleted.")
        return ResponseEntity.ok(mapOf("message" to "Reservation deleted successfully"))
    }



    //Vehicle pick up
    @Operation(
        summary = "Start handover of a reserved vehicle",
        description = "Marks the vehicle as deliverable for the given reservation."
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Vehicle successfullyset as deliverable",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ReservationDTO::class))
            ]),
        ApiResponse(
            responseCode = "404",
            description = "Reservation not found",
            content = [Content(mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class))
            ]),
        ApiResponse(
            responseCode = "400",
            description = "Invalid reservation or vehicle state for start handover operation",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class))
            ]),
        ApiResponse(
            responseCode = "409",
            description = "Vehicle mismatch for reservation",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class))
            ])
    ])
    @PostMapping("/{reservationId}/handover")
    @PreAuthorize("hasRole('STAFF')")
    fun startHandoverVehicle(
        @PathVariable reservationId: Long,
        @RequestParam vehicleId: Long
    ): ResponseEntity<ReservationDTO> {

        logger.info("[startHandoverVehicle] Starting vehicle handover for reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[startHandoverVehicle] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        try {
            val result = reservationService.startHandoverVehicle(reservationId, vehicleId)
            logger.info("[startHandoverVehicle] Handover successful for reservation ID={}", reservationId)
            return ResponseEntity.ok(result)
        } catch (e: ReservationNotFoundException) {
            logger.error("[startHandoverVehicle] Reservation not found for ID: $reservationId")
            throw ReservationNotFoundException(reservationId)
        } catch (e: ReservationStatusException) {
            logger.error("[startHandoverVehicle] Invalid state for reservation ID: $reservationId, cannot set vehicle as deliverable.")
            throw ReservationStatusException(reservationId)
        }catch (e: VehicleStatusException) {
            logger.error("[startHandoverVehicle] Invalid state for vehicle ID: ${vehicleId}, cannot set vehicle as deliverable.")
            throw VehicleStatusException(vehicleId)
        }catch (e: VehicleMismatchException) {
            logger.error("[startHandoverVehicle] Mismatch between vehicle in reservation ID: $reservationId and vehicle ID: $vehicleId")
            throw VehicleMismatchException(reservationId, vehicleId)
        }
    }


    // Customer confirms pickup
    @Operation(
        summary = "Confirm vehicle pickup (by customer)",
        description = "Marks the reservation as PICKED_UP if it is currently in DELIVERABLE state."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Pickup confirmed successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ReservationDTO::class)
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservation not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
                )]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid reservation or vehicle state for pickup confirmation",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
                )]
            )
        ]
    )
    @PostMapping("/{reservationId}/pickup")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun pickedUpVehicleByCustomer(
        @PathVariable reservationId: Long
    ): ResponseEntity<ReservationDTO> {

        logger.info("[pickedUpVehicleByCustomer] Confirm pickup request for reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[pickedUpVehicleByCustomer] Invalid reservation ID: {}", reservationId)
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        return try {
            val result = reservationService.pickedUpVehicleByCustomer(reservationId)
            logger.info("[pickedUpVehicleByCustomer] Pickup confirmed for reservation ID={}", reservationId)
            ResponseEntity.ok(result)
        } catch (e: ReservationNotFoundException) {
            logger.error("[pickedUpVehicleByCustomer] Reservation not found: {}", reservationId)
            throw e
        } catch (e: ReservationStatusException) {
            logger.error("[pickedUpVehicleByCustomer] Invalid state for reservation ID={}, cannot set to PICKED_UP", reservationId)
            throw e
        } catch (e: VehicleStatusException) {
            logger.error("[pickedUpVehicleByCustomer] Vehicle not in valid state for reservation ID={}", reservationId)
            throw e
        }
    }



    //Vehicle return
    @Operation(
        summary = "Return a vehicle",
        description = "Marks the vehicle as returned for the given reservation."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Vehicle returned successfully", content = [Content(mediaType = "application/json", schema = Schema(implementation = ReservationDTO::class))]),
        ApiResponse(responseCode = "404", description = "Reservation not found", content = [Content(mediaType = "application/problem+json", schema = Schema(implementation = ProblemDetail::class))]),
        ApiResponse(responseCode = "400", description = "Invalid reservation or vehicle state for return", content = [Content(mediaType = "application/problem+json", schema = Schema(implementation = ProblemDetail::class))]),
        ApiResponse(
            responseCode = "409",
            description = "Vehicle mismatch for reservation",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class))
            ])
    ])
    @PostMapping("/{reservationId}/return")
    @PreAuthorize("hasRole('STAFF') or hasRole('CUSTOMER')")
    fun returnVehicle(
        @PathVariable reservationId: Long,
        @RequestParam vehicleId: Long,
        @RequestBody @Valid returnVehicleDTO: ReturnVehicleDTO,
    ): ResponseEntity<ReturnReservationDTO> {

        logger.info("[returnVehicle] Processing return for reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[returnVehicle] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        try {
            val result = reservationService.returnVehicle(reservationId, vehicleId, returnVehicleDTO)
            logger.info("[returnVehicle] Return successful for reservation ID={}", reservationId)
            return ResponseEntity.ok(result)
        } catch (e: ReservationNotFoundException) {
            logger.error("[returnVehicle] Reservation not found for ID: $reservationId")
            throw ReservationNotFoundException(reservationId)
        } catch (e: ReservationStatusException) {
            logger.error("[returnVehicle] Invalid state for reservation ID: $reservationId, cannot return vehicle.")
            throw ReservationStatusException(reservationId)
        }catch (e: VehicleStatusException) {
            logger.error("[returnVehicle] Invalid state for vehicle ID: ${vehicleId}, cannot return vehicle.")
            throw VehicleStatusException(vehicleId)
        }catch (e: VehicleMismatchException) {
            logger.error("[returnVehicle] Mismatch between vehicle in reservation ID: $reservationId and vehicle ID: $vehicleId")
            throw VehicleMismatchException(reservationId, vehicleId)
        }
    }


    //Cancel reservation
    @Operation(
        summary = "Cancel a reservation",
        description = "Cancels the given reservation and marks it as cancelled."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Reservation cancelled successfully", content = [Content(mediaType = "application/json", schema = Schema(implementation = ReservationDTO::class))]),
        ApiResponse(responseCode = "404", description = "Reservation not found", content = [Content(mediaType = "application/problem+json", schema = Schema(implementation = ProblemDetail::class))]),
        ApiResponse(responseCode = "400", description = "Invalid reservation or vehicle state for cancellation", content = [Content(mediaType = "application/problem+json", schema = Schema(implementation = ProblemDetail::class))]),
        ApiResponse(
            responseCode = "409",
            description = "Vehicle mismatch for reservation",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class))
            ])
    ])
    @PostMapping("/{reservationId}/cancel")
    @PreAuthorize("hasRole('MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER')")
    fun cancelReservation(
        @PathVariable reservationId: Long,
        @RequestParam vehicleId: Long,
    ): ResponseEntity<ReservationDTO> {

        logger.info("[cancelReservation] Attempting to cancel reservation ID={}", reservationId)

        if (reservationId <= 0) {
            logger.warn("[cancelReservation] Invalid reservation ID: $reservationId")
            throw IllegalArgumentException("Reservation ID must be positive")
        }

        try {
            val result = reservationService.cancelReservation(reservationId, vehicleId)
            logger.info("[cancelReservation] Cancellation successful for reservation ID={}", reservationId)
            return ResponseEntity.ok(result)
        } catch (e: ReservationNotFoundException) {
            logger.error("[cancelReservation] Reservation not found for ID: $reservationId")
            throw ReservationNotFoundException(reservationId)
        } catch (e: ReservationStatusException) {
            logger.error("[cancelReservation] Invalid state for reservation ID: $reservationId, cannot cancel reservation.")
            throw ReservationStatusException(reservationId)
        }catch (e: VehicleStatusException) {
            logger.error("[cancelReservation] Invalid state for vehicle ID: ${vehicleId}, cannot pick up vehicle.")
            throw VehicleStatusException(vehicleId)
        }catch (e: VehicleMismatchException) {
            logger.error("[cancelReservation] Mismatch between vehicle in reservation ID: $reservationId and vehicle ID: $vehicleId")
            throw VehicleMismatchException(reservationId, vehicleId)
        }
    }


}
