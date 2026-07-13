package it.polito.wa2.g01.dtos


import it.polito.wa2.g01.entities.TrackingStatus
import jakarta.validation.constraints.NotBlank

data class TrackingStatusDto(
    @field:NotBlank
    val licensePlate: String,
    @field:NotBlank
    val tracking: Boolean = true
)

fun TrackingStatus.toDto(): TrackingStatusDto = TrackingStatusDto(
    licensePlate = this.licensePlate,
    tracking = this.tracking
)

fun TrackingStatusDto.toEntity(): TrackingStatus = TrackingStatus(
    licensePlate = this.licensePlate,
    tracking = this.tracking
)