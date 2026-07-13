package it.polito.wa2.g01.reservationservice

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.dtos.PaymentCompletedEvent
import it.polito.wa2.g01.reservationservice.services.ReservationService
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class ReservationListener(
    private val reservationService: ReservationService,
    private val objectMapper: ObjectMapper
) {

    private val logger = LoggerFactory.getLogger(ReservationListener::class.java)

    @KafkaListener(
        topics = ["reservation.payment.completed"],
        groupId = "reservation-kafka",
        containerFactory = "stringKafkaListenerContainerFactory"
    )
    fun handlePaymentCompleted(
        message: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {
        try {
            if (message.isEmpty()) {
                ack.acknowledge()
                return
            }
            // Deserialize the message to the PaymentCompletedEvent object
            val event = objectMapper.readValue(message, PaymentCompletedEvent::class.java)

            logger.info("[ReservationListener] Set reservation with ID ${event.reservationId} as paid")
            reservationService.setPaidReservation(event.reservationId)
            logger.info("[ReservationListener] Reservation ${event.reservationId} marked as paid")

            ack.acknowledge()
        } catch (ex: Exception) {
            logger.error("[ReservationListener] Error processing payment completed event: ${ex.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }

}
