package it.polito.wa2.g01.dtos

import java.time.Instant

data class GpsStatsDto(
    val licensePlate: String,
    val points: Int,
    val distanceKm: Double,
    val from: Instant?,
    val to: Instant?
)