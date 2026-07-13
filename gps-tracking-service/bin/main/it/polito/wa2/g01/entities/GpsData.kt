package it.polito.wa2.g01.entities

import it.polito.wa2.g01.dtos.GpsDataDto
import it.polito.wa2.g01.entities.TrackingStatus
import jakarta.persistence.*
import java.time.Instant
import java.time.LocalDateTime

@Entity
 class GpsData(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
       name = "licence_plate",          // <-- FK column in gps_data (c)
       referencedColumnName = "licence_plate" // <-- PK column in tracking_status (c)
    )
    val trackingStatus: TrackingStatus,

    val timestamp: Instant,
    val latitude: Double,
    val longitude: Double
)
