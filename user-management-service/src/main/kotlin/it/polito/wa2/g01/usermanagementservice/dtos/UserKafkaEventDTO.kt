package it.polito.wa2.g01.usermanagementservice.dtos

import it.polito.wa2.g01.usermanagementservice.entities.Notification

data class UserNotificationEvent(
    val userId: Long,
    val message: String,
    val timestamp: String
)


fun UserNotificationEvent.toEntity(): Notification {
    return Notification(
        userId = this.userId,
        message = this.message,
        timestamp = this.timestamp
    )
}

fun Notification.toDTO(): UserNotificationEvent {
    return UserNotificationEvent(
        userId = this.userId,
        message = this.message,
        timestamp = this.timestamp
    )
}