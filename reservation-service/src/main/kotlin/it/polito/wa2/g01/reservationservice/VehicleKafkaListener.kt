package it.polito.wa2.g01.reservationservice

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.dtos.MissedPickupEvent
import it.polito.wa2.g01.reservationservice.dtos.VehicleReassignmentEvent
import it.polito.wa2.g01.reservationservice.services.ReservationEventService
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class VehicleReassignmentListener(
    private val reservationEventService: ReservationEventService,
    private val objectMapper: ObjectMapper
) {
    private val logger = LoggerFactory.getLogger(VehicleReassignmentListener::class.java)

    @KafkaListener(
        topics = ["vehicle-reassignment"],
        groupId = "reservation-kafka",
        containerFactory = "vehicleReassignmentKafkaListenerContainerFactory"

    )
    fun handleVehicleReassignment(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {
        try {
            if (message.isEmpty()) {
                logger.warn("[VehicleReassignmentListener] Empty message received.")
                ack.acknowledge()
                return
            }

            val event = objectMapper.readValue(message, VehicleReassignmentEvent::class.java)
            logger.info("[VehicleReassignmentListener] Handling reassignment for reservation ${event.reservationId}")
            reservationEventService.handleVehicleReassignment(event, customerId = event.customerId)

            ack.acknowledge()
        } catch (ex: Exception) {
            logger.error("[VehicleReassignmentListener] Error processing event: ${ex.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}



@Component
class MissedPickupListener(
    private val reservationEventService: ReservationEventService,
    private val objectMapper: ObjectMapper
) {
    private val logger = LoggerFactory.getLogger(MissedPickupListener::class.java)

    @KafkaListener(
        topics = ["missed-pickup"],
        groupId = "reservation-kafka",
        containerFactory = "stringKafkaListenerContainerFactory"
    )
    fun handleMissedPickup(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {
        try {
            if (message.isEmpty()) {
                logger.warn("[MissedPickupListener] Empty message received.")
                ack.acknowledge()
                return
            }

            val event = objectMapper.readValue(message, MissedPickupEvent::class.java)
            logger.info("[MissedPickupListener] Handling reassignment for reservation ${event.reservationId}")
            reservationEventService.handleMissedPickup(event)

            ack.acknowledge()
        } catch (ex: Exception) {
            logger.error("[MissedPickupListener] Error processing event: ${ex.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}