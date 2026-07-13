package it.polito.wa2.g01.reservationservice.dtos

import it.polito.wa2.g01.reservationservice.entities.Reservation
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated
import io.swagger.v3.oas.annotations.media.Schema
import it.polito.wa2.g01.reservationservice.entities.CleanlinessStatus
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import java.time.LocalDateTime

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

fun Reservation.toDTO(): ReservationDTO = ReservationDTO(
    id = this.id,
    customerId = this.customerId,
    vehicle = this.vehicle.toDTO(),
    startDate = this.startDate,
    endDate = this.endDate,
    status = this.status,
    pickupDeadline = this.pickupDeadline,
    paid = this.paid,
    createdAt = this.createdAt,
    updatedAt = this.updatedAt,
)

fun ReservationDTO.toEntity(vehicleEntity: Vehicle): Reservation = Reservation(
    customerId = this.customerId,
    vehicle = vehicleEntity,
    startDate = this.startDate,
    endDate = this.endDate,
    status = this.status,
    actualEndDate = null,
    pickupDeadline = this.pickupDeadline,
    cleanliness = this.cleanliness,
    damageDescription = this.damageDescription,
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

// Mapping from ReservationCreateDTO to Reservation entity
fun ReservationCreateDTO.toEntity(vehicleEntity: Vehicle): Reservation = Reservation(
    customerId = this.customerId,
    vehicle = vehicleEntity,
    startDate = this.startDate,
    endDate = this.endDate,
    status = this.status,
    pickupDeadline = this.pickupDeadline,
    paid = this.paid,
    cleanliness = CleanlinessStatus.EXCELLENT,
    damageDescription = null,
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