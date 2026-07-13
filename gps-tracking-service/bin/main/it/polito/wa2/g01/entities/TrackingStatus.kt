package it.polito.wa2.g01.entities


import it.polito.wa2.g01.entities.GpsData
import jakarta.persistence.Entity
import jakarta.persistence.*

@Entity
 class TrackingStatus(
    @Id
    @Column(name = "licence_plate")
    val licensePlate: String,
    val tracking: Boolean = true,

    @OneToMany(mappedBy = "trackingStatus", cascade = [CascadeType.ALL], orphanRemoval = true)
    val gpsData: List<GpsData> = emptyList()
)
