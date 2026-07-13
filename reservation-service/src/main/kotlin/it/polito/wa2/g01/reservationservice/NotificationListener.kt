package it.polito.wa2.g01.reservationservice

import it.polito.wa2.g01.reservationservice.dtos.NotificationDTO
import it.polito.wa2.g01.reservationservice.dtos.UserNotificationEvent
import it.polito.wa2.g01.reservationservice.services.NotificationService
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import reactor.core.publisher.Sinks
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class NotificationListener(private val notificationService: NotificationService) {

    private val logger = LoggerFactory.getLogger(NotificationListener::class.java)
    private val formatter = DateTimeFormatter.ISO_DATE_TIME

    @KafkaListener(
        topics = ["user-notifications"],
        groupId = "notification-service",
        containerFactory = "userNotificationKafkaListenerContainerFactory"
    )
    fun consumeUserNotification(event: UserNotificationEvent) {
        logger.info(">>> [KafkaListener] Ricevuto evento da Kafka: $event")

        val ts = try {
            LocalDateTime.parse(event.timestamp, formatter)
        } catch (e: Exception) {
            LocalDateTime.now()
        }

        val notificationDTO = NotificationDTO(
            id = System.currentTimeMillis(), // <-- ID unico
            userId = event.userId,
            message = event.message,
            timestamp = ts
        )

        logger.info(">>> [KafkaListener] Inoltro notifica a userId=${event.userId}")

        // Consiglio: uniforma i tipi (meglio Long)
        notificationService.sendNotification(event.userId.toString(), notificationDTO)
    }
}
