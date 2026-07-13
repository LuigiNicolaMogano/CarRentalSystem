package it.polito.wa2.g01.reservationservice.entities

import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import jakarta.persistence.*

// Enum class for the vehicle
enum class VehicleStatus {
    AVAILABLE, RENTED, MAINTENANCE
}

@Entity
@Table(name = "vehicle")
class Vehicle(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    // Unique identification
    @Column( nullable = false)
    var licensePlate: String,
    @Column( nullable = false)
    var vin: String,  // Vehicle Identification Number

    @Column(nullable = false)
    var kilometersTravelled: Int = 0,
    @Column(nullable = false)
    var remainingFuel: Double = 0.0,
    @Column(nullable = false)
    var totalFuel: Double = 0.0,

    //Maintenance history
    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val maintenanceHistory: MutableList<Maintenance> = mutableListOf(),

    //Additional Notes
    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val noteHistory: MutableList<Note> = mutableListOf(),

    @ManyToOne
    @JoinColumn(name = "car_model_id", nullable = false)
    var model: CarModel,

    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val reservationHistory: MutableList<Reservation> = mutableListOf(),
)

{
    fun update(vehicleDTO: VehicleDTO, model: CarModel) {
        this.vin = vehicleDTO.vin
        this.licensePlate= vehicleDTO.licensePlate
        this.kilometersTravelled = vehicleDTO.kilometersTravelled
        this.remainingFuel = vehicleDTO.remainingFuel
        this.totalFuel = vehicleDTO.totalFuel
        this.model = model
    }

}

