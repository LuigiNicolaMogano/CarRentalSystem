package it.polito.wa2.g01.analyticsservice.dtos


import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class PageResponse<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int,
    val first: Boolean,
    val last: Boolean,
    val empty: Boolean
)

@Validated
data class CarModelDTO(
    @Schema(hidden = true) val id: Long? = null,

    @field:NotBlank(message = "Brand cannot be empty")
    @field:Size(min = 2, max = 50, message = "Brand must be between 2 and 50 characters")
    val brand: String,

    @field:NotBlank(message = "Model cannot be empty")
    @field:Size(min = 2, max = 50, message = "Model must be between 2 and 50 characters")
    val model: String,

    @field:Min(value = 1886, message = "Model year cannot be earlier than 1886")
    val modelYear: Int,

    @field:NotBlank(message = "Description cannot be empty")
    @field:Size(min = 2, max = 700, message = "Description must be between 2 and 700 characters")
    val description: String,

    val image: String = "",

    @field:NotBlank(message = "Segment cannot be empty")
    val segment: String,

    @field:Min(value = 2, message = "At least 2 doors are required")
    @field:Max(value = 5, message = "A car should have no more than 5 doors")
    val doorNumber: Int,

    @field:Min(value = 2, message = "Seating capacity must be at least 2")
    @field:Max(value = 8, message = "Seating capacity cannot exceed 8")
    val seatingCapacity: Int,

    @field:Min(value = 0, message = "Luggage capacity cannot be negative")
    val luggageCapacity: Int,

    @field:NotBlank(message = "Category cannot be empty")
    val category: String,

    @field:NotNull(message = "Engine type cannot be null")
    val engineType: EngineType,

    @field:NotNull(message = "Transmission type cannot be null")
    val transmissionType: TransmissionType,

    @field:NotNull(message = "Drivetrain cannot be null")
    val drivetrain: Drivetrain,

    @field:NotNull(message = "Motor displacement cannot be empty")
    val motorDisplacement: Int,

    @field:NotNull(message = "Air conditioning option cannot be null")
    val airConditioning: Boolean,

    @field:Size(max = 500, message = "Infotainment options must be at most 500 characters")
    val infotainmentOptions: String?,

    @field:NotBlank(message = "Safety features field cannot be empty")
    @field:Size(max = 500, message = "Safety features must be at most 500 characters")
    val safetyFeatures: String,

    @field:NotNull(message = "Rental price cannot be empty")
    @field:Min(value = 0, message = "Daily price cannot be negative")
    val dailyPrice: Double
)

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



@Validated
data class VehicleDTO(
    @Schema(hidden = true) val id: Long? = null,

    @field:NotBlank(message = "License plate cannot be empty")
    @field:Size(min = 2, max = 15, message = "License plate must be between 2 and 15 characters")
    val licensePlate: String,

    @field:NotBlank(message = "VIN cannot be empty")
    @field:Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    val vin: String,

    @field:PositiveOrZero
    val kilometersTravelled: Int,

    @field:PositiveOrZero
    val remainingFuel: Double,

    @field:PositiveOrZero
    val totalFuel: Double,

    val model: CarModelDTO
)

@Validated
data class MaintenanceDTO(
    @Schema(accessMode = Schema.AccessMode.READ_ONLY) // Not accepted as input
    val id: Long? = null,

    @field:NotNull(message = "Maintenance status cannot be null")
    val status: MaintenanceStatus,

    @field:NotNull(message = "Start date cannot be null")
    val startDate: LocalDate,


    val endDate: LocalDate?,

    @field:NotBlank(message = "Maintenance description cannot be empty")
    @field:Size(min = 1, max = 500, message = "Description must be at most 500 characters")
    val description: String,

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    val vehicleId: Long
)

enum class MaintenanceStatus{
    SCHEDULED, IN_PROGRESS, COMPLETED
}

// DTO used for reading Reservation data (e.g. in responses)
@Validated
data class ReservationDTO(
    @Schema(hidden = true) val id: Long? = null,

    @field:NotNull(message = "Customer ID cannot be null")
    val customerId: Long,

    @field:NotNull(message = "Vehicle cannot be null")
    val vehicle: VehicleDTO,

    @field:NotNull(message = "Start date cannot be null")
    val startDate: LocalDateTime,

    @field:NotNull(message = "End date cannot be null")
    val endDate: LocalDateTime,

    @field:NotNull(message = "Reservation status cannot be null")
    val status: ReservationStatus = ReservationStatus.CREATED,

    val pickupDeadline: LocalDateTime?,

    @field:NotBlank
    val cleanliness: CleanlinessStatus = CleanlinessStatus.EXCELLENT,

    val damageDescription: String? = null,


    @Schema(hidden = true)
    @field:NotNull(message = "The paid field of the reservation cannot be null")
    val paid: Boolean = false,

    @Schema(hidden = true) val createdAt: LocalDateTime? = null,
    @Schema(hidden = true) val updatedAt: LocalDateTime? = null,
)




// DTO used specifically for creating a new Reservation
@Validated
data class ReservationCreateDTO(
    @field:NotNull(message = "Customer ID cannot be null")
    val customerId: Long,

    @field:NotNull(message = "Vehicle ID cannot be null")
    val vehicleId: Long, // Only the ID is needed for creation

    @field:NotNull(message = "Start date cannot be null")
    val startDate: LocalDateTime,

    @field:NotNull(message = "End date cannot be null")
    val endDate: LocalDateTime,

    @Schema(hidden = true)
    @field:NotNull(message = "Reservation status cannot be null")
    val status: ReservationStatus = ReservationStatus.CREATED,

    val pickupDeadline: LocalDateTime?,

    @Schema(hidden = true)
    @field:NotNull(message = "The paid field of the reservation cannot be null")
    val paid: Boolean = false,

    @Schema(hidden = true) val createdAt: LocalDateTime? = null
)




// DTO used specifically for updating an existing Reservation
@Validated
data class ReservationUpdateDTO(
    @field:NotNull(message = "Start date cannot be null")
    val startDate: LocalDateTime,

    @field:NotNull(message = "End date cannot be null")
    val endDate: LocalDateTime,

    @Schema(hidden = true) val updatedAt: LocalDateTime? = null
)



// DTO used for returning a vehicle
data class ReturnVehicleDTO(
    val kilometersTravelled: Int,

    @field:PositiveOrZero
    val remainingFuel: Double,

    @field:DecimalMin("0.0", message = "The score must be at least 0")
    @field:DecimalMax("5.0", message = "The score cannot exceed 5")
    val customerReliabilityScore: Double,
    val maintenance : MaintenanceDTO? = null,
    val cleanliness: CleanlinessStatus = CleanlinessStatus.EXCELLENT,
    val damageDescription: String?,
)

data class ReturnReservationDTO(
    val reservationId: Long,
    val vehicleId: Long,
    val kilometersTravelled: Int,
    val remainingFuel: Double,
    val actualEndDate: LocalDateTime,
    val customerReliabilityScore: Double,
    val maintenance: MaintenanceDTO?,
    val cleanliness: CleanlinessStatus = CleanlinessStatus.EXCELLENT,
    val damageDescription: String?,
)

data class RatingRequest(val rating: Double)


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




data class PayPalOrderResponseDTO(
    val orderId: String,
    val status: String,
    val approvalUrl: String?
)

@Validated
data class CreatePaymentOrderDTO(
    @field:NotNull(message = "Reservation ID cannot be null")
    val reservationId: Long,
    @field:NotNull(message = "Customer ID cannot be null")
    val customerId: Long,
    @field:NotNull(message = "Amount cannot be null")
    val amount: BigDecimal,
    val currency: String = "EUR",
    val paypalOrderId: String? = null,
    val approvalPaymentUrl: String? = null,
)

@Validated
data class PaymentOrderResponseDTO(
    val id: Long,
    val status: String,
    val paypalOrderId: String?,
    val reservationId: Long,
    val customerId: Long,
    val amount: BigDecimal,
    val currency: String,
    val approvalPaymentUrl: String? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
)



enum class OrderStatus {
    CREATED,
    PENDING,
    CANCELLED,
    PAID,
    COMPLETED
}


data class PaymentCompletedEvent(
    val reservationId: Long,
    val paymentStatus: String
)