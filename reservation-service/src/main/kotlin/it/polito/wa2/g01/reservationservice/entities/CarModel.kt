package it.polito.wa2.g01.reservationservice.entities

import jakarta.persistence.*

// Enum classes for the car model
enum class EngineType {
    Petrol, Diesel, Electric, Hybrid
}

enum class TransmissionType {
    Manual, Automatic
}

enum class Drivetrain {
    FWD, RWD, AWD
}


//Car model entity
@Entity
@Table(name = "car_model")
class CarModel (
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    //Basic details
    @Column(nullable = false)
    var brand: String,
    @Column(nullable = false)
    var model: String,
    @Column(nullable = false)
    var modelYear: Int,
    @Column(nullable = false)
    var description: String,
    var image: String,
    @Column(nullable = false)
    var segment: String,  // "SUV", "compact", ecc
    @Column(nullable = false)
    var doorNumber: Int,
    @Column(nullable = false)
    var seatingCapacity: Int,
    @Column(nullable = false)
    var luggageCapacity: Int,
    @Column(nullable = false)
    var category: String, //internal classification (used only by agency)

    //Technical details
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var engineType: EngineType,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var transmissionType: TransmissionType,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var drivetrain: Drivetrain,

    @Column(nullable = false)
    var motorDisplacement: Int,

    //Features & extras
    @Column(nullable = false)
    var airConditioning: Boolean,
    @Column(nullable = true)
    var infotainmentOptions: String?,
    @Column(nullable = false)
    var safetyFeatures: String,

    //Rental pricing
    @Column(nullable = false)
    var dailyPrice: Double, //based on model and category

    @OneToMany(mappedBy = "model", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val vehicles: MutableList<Vehicle> = mutableListOf()
)
