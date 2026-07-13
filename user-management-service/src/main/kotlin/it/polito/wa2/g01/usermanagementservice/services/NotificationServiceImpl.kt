package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.dtos.UserNotificationEvent
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import it.polito.wa2.g01.usermanagementservice.dtos.*
import it.polito.wa2.g01.usermanagementservice.repositories.NotificationRepository

@Service
class NotificationServiceImpl(
    private val notificationRepository: NotificationRepository
) {

    private val logger = LoggerFactory.getLogger(NotificationServiceImpl::class.java)

    fun handleNotification(event: UserNotificationEvent) {
        logger.info("[NotificationService] User Notification ${event.userId}: ${event.message}")

        val notificationEntity = event.toEntity()
        notificationRepository.save(notificationEntity)
    }

    fun getNotificationsByUserId(userId: Long): List<UserNotificationEvent> {
        return notificationRepository.findAllByUserId(userId)
            .map { it.toDTO() }
    }
}