package it.polito.wa2.g01.reservationservice.dtos

import java.time.LocalDateTime

enum class AnalyticsEventType {
    RESERVATION_CREATED,
    VEHICLE_RETURNED,
    PAYMENT_COMPLETED,
    MISSED_PICKUP,
    VEHICLE_REASSIGNMENT,
    // Add more event types as needed
}

data class AnalyticsEventDTO(
    val eventType: AnalyticsEventType,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val reservationId: Long? = null,
    val customerId: Long? = null,
    val vehicleId: Long? = null,
    val details: Map<String, Any?> = emptyMap()
)
