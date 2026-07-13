package it.polito.wa2.g01.dtos

import it.polito.wa2.g01.entities.TrackingStatus
import it.polito.wa2.g01.entities.GpsData
import it.polito.wa2.g01.repositories.TrackingStatusRepository
import java.time.LocalDateTime

import java.time.Instant

data class GpsDataDto(
    val licensePlate: String,
    val timestamp: Instant,
    val latitude: Double,
    val longitude: Double
)



fun GpsData.toDTO(): GpsDataDto = GpsDataDto(
    licensePlate = this.trackingStatus.licensePlate,
    timestamp = this.timestamp,
    latitude = this.latitude,
    longitude = this.longitude
)

fun GpsDataDto.toEntity(trackingStatusRepository: TrackingStatusRepository): GpsData {
    val trackingStatus = trackingStatusRepository.findById(licensePlate.toString())
        .orElseThrow { IllegalArgumentException("TrackingStatus with licensePlate $licensePlate not found") }

    return GpsData(
        trackingStatus = trackingStatus,
        timestamp = this.timestamp,
        latitude = this.latitude,
        longitude = this.longitude
    )
}