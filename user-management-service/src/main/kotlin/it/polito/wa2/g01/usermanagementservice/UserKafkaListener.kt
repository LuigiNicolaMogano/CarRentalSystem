package it.polito.wa2.g01.usermanagementservice

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.usermanagementservice.dtos.UserNotificationEvent

import it.polito.wa2.g01.usermanagementservice.services.NotificationServiceImpl
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class UserNotificationListener(
    private val objectMapper: ObjectMapper,
    private val notificationServiceImpl: NotificationServiceImpl
) {

    private val logger = LoggerFactory.getLogger(UserNotificationListener::class.java)

    @KafkaListener(
        topics = ["user-notifications"],
        groupId = "user-management-group"
    )
    fun handleUserNotification(
        message: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment
    ) {
        try {
            if (message.isBlank()) {
                ack.acknowledge()
                return
            }

            val event = objectMapper.readValue(message, UserNotificationEvent::class.java)

            logger.info("[UserNotificationListener] Received notification for user ${event.userId}")
            notificationServiceImpl.handleNotification(event)

            ack.acknowledge()
        } catch (ex: Exception) {
            logger.error("[UserNotificationListener] Error processing notification: ${ex.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}