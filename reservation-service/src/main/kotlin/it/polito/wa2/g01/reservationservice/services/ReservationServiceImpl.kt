package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.AnalyticsEventProducer
import it.polito.wa2.g01.reservationservice.controllers.*
import it.polito.wa2.g01.reservationservice.dtos.*
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import it.polito.wa2.g01.reservationservice.entities.VehicleStatus
import it.polito.wa2.g01.reservationservice.repositories.ReservationRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

/**
 * Service class for managing reservations.
 */
@Service
@Primary
@Transactional
@Validated
class ReservationServiceImpl(
    private val reservationRepository: ReservationRepository,
    private val vehicleRepository: VehicleRepository,
    private val vehicleService: VehicleService,
    private val userManagementService: UserManagementService,
    private val reservationTimeoutService: ReservationTimeoutService,
    private val reservationEventService: ReservationEventService,
    private val maintenanceService: MaintenanceServiceImpl,
    //private val kafkaTemplate: KafkaTemplate<String, AnalyticsEventDTO>,
    private val analyticsEventProducer: AnalyticsEventProducer,
    private val trackingStatusClient: TrackingStatusClient
): ReservationService {

    private val logger = LoggerFactory.getLogger(ReservationServiceImpl::class.java)

    private fun publishAnalyticsEvent(eventType: AnalyticsEventType, reservationId: Long?, customerId: Long?, vehicleId: Long?, details: Map<String, Any?> = emptyMap()) {
        val event = AnalyticsEventDTO(
            eventType = eventType,
            timestamp = LocalDateTime.now(),
            reservationId = reservationId,
            customerId = customerId,
            vehicleId = vehicleId,
            details = details
        )

        //kafkaTemplate.send("analytics-events", event)
        analyticsEventProducer.sendAnalyticsEvent(event)
        logger.info("[Analytics] Event published: $eventType for reservationId=$reservationId")
    }



    /*
        GET
     */
    override fun getAllReservations(
        vehicleId: Long?,
        customerId: Long?,
        status: ReservationStatus?,
        startDate: LocalDateTime?,
        endDate: LocalDateTime?,
        pageable: Pageable
    ): Page<ReservationDTO> {
        logger.info("[getAllReservations] Fetching all reservations with filters - vehicleId=$vehicleId, customerId=$customerId, status=$status, from=$startDate, to=$endDate")
        try {
            val statusEnum = status?.let { ReservationStatus.valueOf(it.name) }
            return reservationRepository.findAllByFilters(vehicleId, customerId, statusEnum, startDate, endDate, pageable).map { it.toDTO() }
        } catch (e: Exception) {
            logger.error("[getAllReservations] Error fetching reservations", e)
            throw e
        }
    }

    override fun getReservationById(reservationId: Long): ReservationDTO {
        logger.info("[getReservationById] Fetching reservation with ID: $reservationId")
        return reservationRepository.findById(reservationId).orElseThrow {
            logger.error("[getReservationById] Reservation with ID: $reservationId not found")
            ReservationNotFoundException(reservationId)
        }.toDTO()
    }

    override fun getReservationsByCustomerId(customerId: Long, pageable: Pageable): Page<ReservationDTO> {
        logger.info("[getReservationsByCustomerId] Fetching reservations for user ID: $customerId")
        return reservationRepository.findByCustomerId(customerId, pageable).map { it.toDTO() }
    }


    /*
        RESERVATION LIFECYCLE
     */
    //@@@@@
    @Transactional
    override fun createReservation(@Valid reservationDTO: ReservationCreateDTO): ReservationDTO {
        logger.info("[createReservation] Creating new reservation for customer ID: ${reservationDTO.customerId}")

        val vehicle = vehicleRepository.findById(reservationDTO.vehicleId).orElseThrow {
            logger.warn("[createReservation] Vehicle with ID: ${reservationDTO.vehicleId} not found.")
            VehicleNotFoundException(reservationDTO.vehicleId)
        }

        // Check customer eligibility before creating reservation
        if (!userManagementService.isCustomerEligible(reservationDTO.customerId)) {
            logger.warn("[createReservation] Customer with ID: ${reservationDTO.customerId} is not eligible for reservation.")
            throw CustomerNotEligibleException(reservationDTO.customerId)
        }

        // Check that the vehicle is not already rented or under maintenance in the desired range of date
        val availableVehicles = vehicleRepository.findAvailableVehicles(reservationDTO.startDate, reservationDTO.endDate, null, Pageable.unpaged())
        val isVehicleAvailable = availableVehicles.any { it.id == reservationDTO.vehicleId }

        if (!isVehicleAvailable) {
            logger.warn("[createReservation] Vehicle ID={} not available between {} and {}", reservationDTO.vehicleId, reservationDTO.startDate, reservationDTO.endDate)
            throw VehicleNotAvailableException(reservationDTO.vehicleId)
        }

        val saved = reservationRepository.save(reservationDTO.toEntity(vehicle))
        logger.info("[createReservation] Reservation created with ID: ${saved.id}")


        // --- ANALYTICS EVENT---
        publishAnalyticsEvent(
            eventType = AnalyticsEventType.RESERVATION_CREATED,
            reservationId = saved.id,
            customerId = saved.customerId,
            vehicleId = saved.vehicle.id,
            details = mapOf(
                "startDate" to reservationDTO.startDate.toString(),
                "endDate" to reservationDTO.endDate.toString()
            )
        )
        logger.info("[createReservation] Analytics event published for reservation ID: ${saved.id}")

        return saved.toDTO()
    }


    // STAFF ->  Reservation status from CREATED to DELIVERABLE
    @Transactional
    override fun startHandoverVehicle(reservationId: Long, vehicleId: Long): ReservationDTO {
        logger.info("[startHandoverVehicle] Starting handover vehicle process for reservation ID: $reservationId by STAFF")

        val reservation = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[startHandoverVehicle] Reservation ID={} not found", reservationId)
            ReservationNotFoundException(reservationId)
        }

        if (reservation.status != ReservationStatus.CREATED) {
            logger.warn("[startHandoverVehicle] Reservation with ID: $reservationId is not in CREATED state.")
            throw ReservationStatusException(reservationId)
        }

        if (reservation.vehicle.id != vehicleId) {
            logger.warn("[startHandoverVehicle] Vehicle ID mismatch: reservation vehicle ID ${reservation.vehicle.id} != requested vehicle ID $vehicleId")
            throw VehicleMismatchException(reservationId, vehicleId)
        }

        val actualVehicleStatus = vehicleService.getCurrentStatus(reservation.vehicle.id)
        if (actualVehicleStatus != VehicleStatus.RENTED) {
            logger.warn("[startHandoverVehicle] Vehicle with ID: ${reservation.vehicle.id} is not in RENTED state.")
            throw VehicleStatusException(reservation.vehicle.id)
        }

        // Persist a deadline: the time by which the customer must actually "pick up" the car
        val graceMinutes = 30L
        val pickupDeadline = LocalDateTime.now().plusMinutes(graceMinutes).plusHours(2)

        reservation.status = ReservationStatus.DELIVERABLE // Change status from CREATED to DELIVERABLE
        reservation.pickupDeadline = pickupDeadline

        val saved = reservationRepository.save(reservation)
        logger.info("[startHandoverVehicle] Reservation with ID: ${saved.id} can now be picked up by the customer -> DELIVERABLE (deadline ${pickupDeadline})")

        // Schedule the timeout *after the commit* to avoid “zombie” timers in case of a rollback
        TransactionSynchronizationManager
            .registerSynchronization(object : TransactionSynchronization {
                override fun afterCommit() {
                    reservationTimeoutService.scheduleReservationTimeout(
                        reservationId = saved.id,
                        vehicleId = vehicleId,
                        timeoutMinutes = graceMinutes
                    ) { res -> res }
                }
            })

        return saved.toDTO()
    }


    // CUSTOMER -> Reservation status from DELIVERABLE to PICKED_UP
    @Transactional
    override fun pickedUpVehicleByCustomer(reservationId: Long): ReservationDTO {
        logger.info("[pickedUpVehicleByCustomer] Customer confirms pickup for reservation ID: {}", reservationId)

        val reservation = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[pickedUpVehicleByCustomer] Reservation ID: {} not found", reservationId)
            ReservationNotFoundException(reservationId)
        }

        // Idempotency: already picked up
        if (reservation.status == ReservationStatus.PICKED_UP) {
            logger.info("[pickedUpVehicleByCustomer] Reservation ID: {} already PICKED_UP → no operation", reservationId)
            return reservation.toDTO()
        }

        if (reservation.status != ReservationStatus.DELIVERABLE) {
            logger.warn("[pickedUpVehicleByCustomer] Reservation with ID: $reservationId is not in DELIVERABLE state.")
            throw ReservationStatusException(reservationId)
        }

        // Sanity: vehicle should still be RENTED (set at handover)
        val vehStatus = vehicleService.getCurrentStatus(reservation.vehicle.id)
        if (vehStatus != VehicleStatus.RENTED) {
            logger.warn(
                "[pickedUpVehicleByCustomer] Vehicle ID: {} not RENTED at pickup (current={})",
                reservation.vehicle.id, vehStatus
            )
            throw VehicleStatusException(reservation.vehicle.id)
        }

        reservation.status = ReservationStatus.PICKED_UP
        val updatedReservation = reservationRepository.save(reservation)
        trackingStatusClient.startTracking(updatedReservation.vehicle.licensePlate)

        logger.info("[pickedUpVehicleByCustomer] Reservation with ID: ${updatedReservation.id} is now PICKED_UP.")
        return updatedReservation.toDTO()
    }


    // STAFF -> Reservation status from PICKED_UP to RETURNED/DELAYED
    @Transactional
    override fun returnVehicle(reservationId: Long, vehicleId: Long, returnVehicleDTO: ReturnVehicleDTO): ReturnReservationDTO {
        logger.info("[returnVehicle] Processing return for reservation ID: $reservationId")
        var reservationFinalStatus = "" //RETURNED or DELAYED

        val reservation = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[returnVehicle] Reservation ID={} not found", reservationId)
            ReservationNotFoundException(reservationId)
        }

        if (reservation.status != ReservationStatus.PICKED_UP) {
            logger.warn("[returnVehicle] Reservation with ID: $reservationId is not in PICKED_UP state.")
            throw ReservationStatusException(reservationId)
        }

        if (reservation.vehicle.id != vehicleId) {
            logger.warn("[returnVehicle] Vehicle ID mismatch: reservation vehicle ID ${reservation.vehicle.id} != requested vehicle ID $vehicleId")
            throw VehicleMismatchException(reservationId, vehicleId)
        }

        val vehicle = reservation.vehicle

        val actualVehicleStatus = vehicleService.getCurrentStatus(reservation.vehicle.id)
        if (actualVehicleStatus != VehicleStatus.RENTED) { // Vehicle should be in RENTED state
            logger.warn("[returnVehicle] Vehicle with ID: ${vehicle.id} is not in RENTED state.")
            throw VehicleStatusException(vehicle.id)
        }

        // Updating vehicle details
        vehicle.kilometersTravelled += returnVehicleDTO.kilometersTravelled
        vehicle.remainingFuel = returnVehicleDTO.remainingFuel
        vehicleRepository.save(vehicle)

        // Rating customer
        val rating = RatingRequest(returnVehicleDTO.customerReliabilityScore)
        userManagementService.saveCustomerRating(
            customerId = reservation.customerId,
            rating = rating
        )

        // Return with delay
        if(reservation.endDate < LocalDateTime.now()) {
            val delayMinutes = java.time.Duration.between(reservation.endDate, LocalDateTime.now()).toMinutes()
            logger.info("[returnVehicle] Registering delay of $delayMinutes minutes for reservation ID: $reservationId")
            reservationFinalStatus = "DELAYED"
            setDelay(reservationId, delayMinutes)
        }else{
            // No delay
            reservationFinalStatus = "RETURNED"
        }

        // Return with maintenance
        if(returnVehicleDTO.maintenance != null) {
            logger.info("[returnVehicle] Creating maintenance for vehicle {}", vehicleId)
            maintenanceService.createMaintenance(vehicleId, returnVehicleDTO.maintenance)
        } else {
            logger.info("[returnVehicle] No maintenance record provided for vehicle ID: $vehicleId")
        }


        // Updating reservation status
        reservation.actualEndDate = LocalDateTime.now().plusHours(2)
        reservation.status = ReservationStatus.valueOf(reservationFinalStatus)
        reservation.cleanliness = returnVehicleDTO.cleanliness
        reservation.damageDescription = returnVehicleDTO.damageDescription
        val updatedReservation = reservationRepository.save(reservation)
        trackingStatusClient.stopTracking(updatedReservation.vehicle.licensePlate)

        val returnReservationDTO = ReturnReservationDTO(
            reservationId = updatedReservation.id,
            vehicleId = vehicle.id,
            customerReliabilityScore = returnVehicleDTO.customerReliabilityScore,
            maintenance = returnVehicleDTO.maintenance,
            actualEndDate = LocalDateTime.now(),
            kilometersTravelled = returnVehicleDTO.kilometersTravelled,
            remainingFuel = returnVehicleDTO.remainingFuel,
            cleanliness = returnVehicleDTO.cleanliness,
            damageDescription = returnVehicleDTO.damageDescription
        )

        logger.info("[returnVehicle] Reservation with ID: ${updatedReservation.id} has been returned. Vehicle ${vehicle.id} updated.")
        return returnReservationDTO
    }


    // CUSTOMER -> set reservation as paid (only if status is RETURNED)
    //@@@@@
    @Transactional
    override fun setPaidReservation(reservationId: Long): ReservationDTO {
        logger.info("[setPaidReservation] Updating reservation with ID: $reservationId")

        val existing = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[setPaidReservation] Reservation ID: {} not found", reservationId)
            ReservationNotFoundException(reservationId)
        }

        if(existing.status != ReservationStatus.RETURNED) {
            logger.warn("[setPaidReservation] Reservation with ID: $reservationId cannot be updated as it is not in 'RETURNED' status.")
            throw ReservationStatusException(reservationId)
        }

        existing.paid = true
        return reservationRepository.save(existing).toDTO()
    }


    // Find all reservations that may be impacted by a delay and try to reassign vehicles
    @Transactional
    override fun setDelay(reservationId: Long, delayMinutes: Long): MutableList<ReservationDTO> {
        logger.info("[createDelay] Handling delay of $delayMinutes minutes for reservation ID: $reservationId")

        val createdReservations = mutableListOf<ReservationDTO>()

        if (delayMinutes <= 0) {
            logger.warn("[createDelay] Invalid delay: $delayMinutes")
            throw IllegalArgumentException("Delay must be a positive number")
        }

        val reservation = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[createDelay] Reservation ID: $reservationId not found")
            ReservationNotFoundException(reservationId)
        }


        // Handling impacted reservations
        val originalEnd = reservation.endDate
        val newEnd = originalEnd.plusMinutes(delayMinutes)

        val impactedReservations = reservationRepository.findImpactedReservations(
            vehicleId = reservation.vehicle.id,
            originalEndDate = originalEnd,
            newEndDate = newEnd,
            status = ReservationStatus.CREATED
        )

        if(impactedReservations.isEmpty()) {
            logger.info("[createDelay] No reservations impacted by the delay of reservation ID: $reservationId")
            return createdReservations
        }


        for (res in impactedReservations) {
            // Cancel the impacted reservation
            cancelReservation(res.id, reservation.vehicle.id)

            // Find an alternative vehicle for the impacted reservation
            val availableVehicles = vehicleRepository.findAvailableVehicles(
                res.startDate,
                res.endDate,
                null,
                Pageable.unpaged()
            )

            val newVehicle = availableVehicles.content.firstOrNull()
            if (newVehicle != null) {
                // Recreate the reservation with the new vehicle
                val newReservationDTO = ReservationCreateDTO(
                    customerId = res.customerId,
                    vehicleId = newVehicle.id,
                    startDate = res.startDate,
                    endDate = res.endDate,
                    status = ReservationStatus.CREATED,
                    paid = res.paid,
                    createdAt = LocalDateTime.now(),
                    pickupDeadline = res.pickupDeadline
                )
                val created = createReservation(newReservationDTO)
                createdReservations.add(created)
            }

            // Notify the customer about the vehicle reassignment
            reservationEventService.handleVehicleReassignment(
                VehicleReassignmentEvent(
                    reservationId = res.id,
                    customerId = res.customerId,
                    oldVehicleId =  reservation.vehicle.id,
                    newVehicleId = newVehicle?.id,
                    reason = "Vehicle delayed due to a previous reservation"
                ),
                res.customerId
            )
        }

        return createdReservations
    }


    //@@@@@
    override fun updateReservation(reservationId: Long, @Valid reservationDTO: ReservationUpdateDTO): ReservationDTO {
        logger.info("Updating reservation with ID: $reservationId")

        val existing = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[updateReservation] Reservation ID={} not found", reservationId)
            ReservationNotFoundException(reservationId)
        }

        if(existing.status != ReservationStatus.CREATED) {
            logger.warn("Reservation with ID: $reservationId cannot be updated as it is not in 'CREATED' status.")
            throw ReservationStatusException(reservationId)
        }

        // Check availability of the vehicle before the update, excluding the current reservation (if the customer is updating their own reservation)
        val availableVehicles = vehicleRepository.findAvailableVehicles(reservationDTO.startDate, reservationDTO.endDate, null, Pageable.unpaged(), existing.customerId)
        val isVehicleAvailable = availableVehicles.any { it.id == existing.vehicle.id }

        if (!isVehicleAvailable) {
            logger.warn("Vehicle with ID: ${existing.vehicle.id} is not available between ${reservationDTO.startDate} and ${reservationDTO.endDate}.")
            throw VehicleNotAvailableException(existing.vehicle.id)
        }

        existing.startDate = reservationDTO.startDate
        existing.endDate = reservationDTO.endDate

        return reservationRepository.save(existing).toDTO()
    }



    //@@@@@
    @Transactional
    override fun cancelReservation(reservationId: Long, vehicleId: Long): ReservationDTO {
        logger.info("[cancelReservation] Attempting to cancel reservation with ID: $reservationId")

        val reservation = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[cancelReservation] Reservation with ID: $reservationId not found.")
            ReservationNotFoundException(reservationId)
        }

        if (reservation.status != ReservationStatus.CREATED) {
            logger.warn("[cancelReservation] Cannot cancel reservation with ID: $reservationId because it is not in CREATED state.")
            throw ReservationStatusException(reservationId)
        }

        if (reservation.vehicle.id != vehicleId) {
            logger.warn("[cancelReservation] Vehicle ID mismatch: reservation vehicle ID ${reservation.vehicle.id} != requested vehicle ID $vehicleId")
            throw VehicleMismatchException(reservationId, vehicleId)
        }

        // Updating reservation status to CANCELLED
        reservation.status = ReservationStatus.CANCELLED
        val updatedReservation = reservationRepository.save(reservation)

        logger.info("[cancelReservation] Reservation with ID: ${updatedReservation.id} has been cancelled.")
        return updatedReservation.toDTO()
    }

    //@@@@@
    @Transactional
    override fun cancelForMissedPickup(reservationId: Long, vehicleId: Long): ReservationDTO {
        logger.info(
            "[cancelForMissedPickup] Starting no-show cancellation: reservationId={}, vehicleId={}",
            reservationId, vehicleId
        )
        val res = reservationRepository.findById(reservationId).orElseThrow {
            logger.warn("[cancelForMissedPickup] Reservation ID: {} not found", reservationId)
            ReservationNotFoundException(reservationId)
        }
        if (res.status != ReservationStatus.DELIVERABLE) {
            logger.info(
                "[cancelForMissedPickup] Reservation ID: {} is not DELIVERABLE (status={}); no action",
                reservationId, res.status
            )
            return res.toDTO()
        }

        // Set reservation as CANCELLED for missed pickup
        res.status = ReservationStatus.CANCELLED

        val saved = reservationRepository.save(res)
        logger.info(
            "[cancelForMissedPickup] No-show cancellation completed for reservation {} (finalStatus={})",
            saved.id, saved.status
        )

        return saved.toDTO()
    }



    override fun deleteReservation(reservationId: Long) {
        logger.info("[deleteReservation] Deleting reservation with ID: $reservationId")
        if (!reservationRepository.existsById(reservationId)) {
            logger.warn("[deleteReservation] Reservation with ID: $reservationId not found, cannot delete")
            throw ReservationNotFoundException(reservationId)
        }
        reservationRepository.deleteById(reservationId)
        logger.info("[deleteReservation] Reservation with ID: $reservationId successfully deleted")
    }

}