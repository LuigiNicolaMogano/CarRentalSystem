package it.polito.wa2.g01.reservationservice.dtos

import io.swagger.v3.oas.annotations.media.Schema
import it.polito.wa2.g01.reservationservice.controllers.CarModelNotFoundException
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated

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


fun Vehicle.toDTO(): VehicleDTO= VehicleDTO (
    id = this.id,
    licensePlate = this.licensePlate,
    vin = this.vin,
    kilometersTravelled = this.kilometersTravelled,
    remainingFuel = this.remainingFuel,
    totalFuel = this.totalFuel,
    model = this.model.toDTO()
)

fun VehicleDTO.toEntity(carModelRepository: CarModelRepository): Vehicle {
    val carModel = carModelRepository.findById(this.model.id!!)
        .orElseThrow { CarModelNotFoundException(this.model.id!!) }

    return Vehicle(
        licensePlate = this.licensePlate,
        vin = this.vin,
        kilometersTravelled = this.kilometersTravelled,
        remainingFuel = this.remainingFuel,
        totalFuel = this.totalFuel,
        model = carModel,
    )
}