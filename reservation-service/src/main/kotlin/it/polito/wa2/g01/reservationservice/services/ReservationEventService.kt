package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.MissedPickupEvent
import it.polito.wa2.g01.reservationservice.dtos.UserNotificationEvent
import it.polito.wa2.g01.reservationservice.dtos.VehicleReassignmentEvent
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class ReservationEventService(
    private val kafkaTemplate: KafkaTemplate<String, UserNotificationEvent>,
) {
    private val logger = LoggerFactory.getLogger(ReservationEventService::class.java)

    /**
     * Handles the vehicle reassignment event by updating the reservation status and notifying the user.
     * If a new vehicle is assigned, it creates a new reservation; otherwise, it cancels the existing one.
     */
    fun handleVehicleReassignment(event: VehicleReassignmentEvent, customerId: Long) {
        logger.info("[ReservationEventService] Handling reassignment for reservation ${event.reservationId}")

        if(event.newVehicleId != null){
            logger.info("[ReservationEventService] Reservation reassigned. New ID: ${event.reservationId}")

            kafkaTemplate.send("user-notifications", UserNotificationEvent(
                userId = customerId,
                message = "Your reservation has been updated due to technical issues. A new vehicle has been assigned.",
                timestamp = LocalDateTime.now().plusHours(2).toString()
            ))
        }else{
            logger.info("[ReservationEventService] Reservation deleted. No new vehicle assigned for reservation ${event.reservationId}")

            kafkaTemplate.send("user-notifications", UserNotificationEvent(
                userId = customerId,
                message = "Your reservation has been deleted due to technical issues. Please contact support for further assistance.",
                timestamp = LocalDateTime.now().plusHours(2).toString()
            ))
        }
    }


    /**
     * Handles the missed pickup event by cancelling the reservation and notifying the user.
     */
    fun handleMissedPickup(event: MissedPickupEvent) {
        logger.info("[ReservationEventService] Handling missing pickup for reservation ${event.reservationId}")

        kafkaTemplate.send("user-notifications", UserNotificationEvent(
            userId = event.userId,
            message = event.reason,
            timestamp = LocalDateTime.now().plusHours(2).toString()
        ))

    }
}
