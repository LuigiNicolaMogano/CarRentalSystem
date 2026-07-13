package it.polito.wa2.g01.reservationservice.dtos

data class VehicleReassignmentEvent(
    val reservationId: Long,
    val customerId: Long,
    val oldVehicleId: Long,
    val newVehicleId: Long?,
    val reason: String
)

data class UserNotificationEvent(
    val userId: Long,
    val message: String,
    val timestamp: String
)


data class MissedPickupEvent(
    val userId: Long,
    val reservationId: Long,
    val reason: String
)