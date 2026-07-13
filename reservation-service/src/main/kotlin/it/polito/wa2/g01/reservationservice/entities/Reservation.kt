package it.polito.wa2.g01.reservationservice.entities

import jakarta.persistence.*
import java.time.LocalDateTime

enum class ReservationStatus {
    CREATED,
    DELIVERABLE, // the reservation becomes active
    PICKED_UP, // keys are collected
    DELAYED, // keys are returned late
    RETURNED, //vehicle and keys are returned
    CANCELLED
}

enum class CleanlinessStatus {
    EXCELLENT, GOOD, FAIR, POOR
}

@Entity
@Table(name = "reservation")
class Reservation (
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Column(nullable = false)
    val customerId: Long,

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    val vehicle: Vehicle,

    @Column(nullable = false)
    var startDate: LocalDateTime,

    @Column(nullable = false)
    var endDate: LocalDateTime,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ReservationStatus = ReservationStatus.CREATED,

    @Column(name = "pickup_deadline")
    var pickupDeadline: LocalDateTime? = null,

    @Column(nullable = false)
    var paid: Boolean = false,

    @Column(nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now().plusHours(2), // tells us when the reservation was made

    // allows us to keep track of changes (e.g. change of dates, status)
    @Column
    var updatedAt: LocalDateTime? = null,

    @Column
    var actualEndDate: LocalDateTime? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var cleanliness: CleanlinessStatus = CleanlinessStatus.EXCELLENT,
    @Column
    var damageDescription: String? = null,
) {

    @PreUpdate
     fun onUpdate() {
        this.updatedAt = LocalDateTime.now().plusHours(2)
    }

}

fun Reservation.effectiveEnd(): LocalDateTime {
    val base = this.actualEndDate ?: this.endDate
    val bufferMinutes = when (this.cleanliness) {
        CleanlinessStatus.EXCELLENT -> 15
        CleanlinessStatus.GOOD -> 30
        CleanlinessStatus.FAIR -> 45
        CleanlinessStatus.POOR -> 60
    }
    return base.plusMinutes(bufferMinutes.toLong())
}

