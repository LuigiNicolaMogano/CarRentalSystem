package it.polito.wa2.g01.reservationservice.entities

import jakarta.persistence.*
import java.time.LocalDate

enum class MaintenanceStatus{
    SCHEDULED, IN_PROGRESS, COMPLETED
}

@Entity
@Table(name = "maintenance")
class Maintenance(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: MaintenanceStatus,

    @Column(nullable = false)
    var startDate: LocalDate, // Start date of maintenance

    @Column(nullable = true)
    var endDate: LocalDate?, // Completion date (nullable, since it might be in progress)

    @Column(nullable = false)
    var description: String, // Maintenance description (e.g., "Oil Change", "Brake Replacement")

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    val vehicle: Vehicle,
)
