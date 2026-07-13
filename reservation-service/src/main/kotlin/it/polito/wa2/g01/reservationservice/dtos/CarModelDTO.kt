package it.polito.wa2.g01.reservationservice.dtos

import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated
import io.swagger.v3.oas.annotations.media.Schema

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
    val dailyPrice: Double,

    @Schema(
        description = "Number of vehicles for this model",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val vehiclesCount: Int
)

fun CarModel.toDTO(): CarModelDTO = CarModelDTO(
    id = this.id,
    brand = this.brand,
    model = this.model,
    description = this.description,
    image = this.image,
    modelYear = this.modelYear,
    segment = this.segment,
    doorNumber = this.doorNumber,
    seatingCapacity = this.seatingCapacity,
    luggageCapacity = this.luggageCapacity,
    category = this.category,
    engineType = this.engineType,
    transmissionType = this.transmissionType,
    drivetrain = this.drivetrain,
    motorDisplacement = this.motorDisplacement,
    airConditioning = this.airConditioning,
    infotainmentOptions = this.infotainmentOptions,
    safetyFeatures = this.safetyFeatures,
    dailyPrice = this.dailyPrice,
    vehiclesCount = this.vehicles.size
)

fun CarModelDTO.toEntity(): CarModel = CarModel(
    brand = this.brand,
    model = this.model,
    description = this.description,
    image = this.image,
    modelYear = this.modelYear,
    segment = this.segment,
    doorNumber = this.doorNumber,
    seatingCapacity = this.seatingCapacity,
    luggageCapacity = this.luggageCapacity,
    category = this.category,
    engineType = this.engineType,
    transmissionType = this.transmissionType,
    drivetrain = this.drivetrain,
    motorDisplacement = this.motorDisplacement,
    airConditioning = this.airConditioning,
    infotainmentOptions = this.infotainmentOptions,
    safetyFeatures = this.safetyFeatures,
    dailyPrice = this.dailyPrice
)
