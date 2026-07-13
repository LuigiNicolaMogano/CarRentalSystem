package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.MissedPickupEvent
import it.polito.wa2.g01.reservationservice.dtos.ReservationDTO
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.springframework.context.annotation.Lazy

@Service
class ReservationTimeoutService(
    @Lazy private val reservationService: ReservationService,
    private val reservationEventService: ReservationEventService
) {

    private val logger = LoggerFactory.getLogger(ReservationTimeoutService::class.java)
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

    @Async
    fun scheduleReservationTimeout(
        reservationId: Long,
        vehicleId: Long,
        timeoutMinutes: Long = 1L,
        onResult: (ReservationDTO?) -> ReservationDTO?
    ) {
        logger.info(
            "[scheduleReservationTimeout] Scheduling cancellation for reservation {} in {} minutes",
            reservationId, timeoutMinutes
        )

        scheduler.schedule({
            try {
                logger.info(
                    "[scheduleReservationTimeout] Checking reservation {} for potential timeout cancellation...",
                    reservationId
                )
                val reservation = reservationService.getReservationById(reservationId)

                when (reservation.status) {
                    ReservationStatus.DELIVERABLE -> {
                        // No-show: cancel reservation and notify
                        reservationService.cancelForMissedPickup(reservationId, vehicleId)
                        // Notify the customer about the missed pickup
                        reservationEventService.handleMissedPickup(
                            MissedPickupEvent(
                                userId = reservation.customerId,
                                reservationId = reservationId,
                                reason = "Vehicle was not picked up within the allowed time window"
                            )
                        )
                        onResult(reservationService.getReservationById(reservationId))
                        logger.info(
                            "[scheduleReservationTimeout] Reservation {} cancelled due to missed pickup",
                            reservationId
                        )
                    }

                    ReservationStatus.PICKED_UP -> {
                        // The customer has picked up the vehicle: no action
                        onResult(reservation)
                        logger.info(
                            "[scheduleReservationTimeout] Reservation {} already PICKED_UP → no action",
                            reservationId
                        )
                    }

                    else -> {
                        // Other states: no action
                        onResult(reservation)
                        logger.info(
                            "[scheduleReservationTimeout] Reservation {} in state {} → no action",
                            reservationId, reservation.status
                        )
                    }
                }
            } catch (ex: Exception) {
                logger.warn(
                    "[scheduleReservationTimeout] Cancellation skipped or failed for reservation {}: {}",
                    reservationId, ex.message
                )
                onResult(null)
            }
        }, timeoutMinutes, TimeUnit.MINUTES)

        logger.info(
            "[scheduleReservationTimeout] Cancellation scheduled for reservation {} in {} minutes",
            reservationId, timeoutMinutes
        )
    }
}
