package it.polito.wa2.g01.reservationservice.dtos

import it.polito.wa2.g01.reservationservice.entities.Maintenance
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.validation.annotation.Validated
import java.time.LocalDate
import io.swagger.v3.oas.annotations.media.Schema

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

fun Maintenance.toDTO(): MaintenanceDTO {
    return MaintenanceDTO(id, status, startDate, endDate, description, vehicle.id)
}

data class MaintenanceResponseDTO(
    val maintenance: MaintenanceDTO,
    val reassignedReservations: List<ReservationCreateDTO>
)

