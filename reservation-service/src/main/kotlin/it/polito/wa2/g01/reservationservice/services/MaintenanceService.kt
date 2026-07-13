package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.*
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.time.LocalDate

@Service
@Validated
interface MaintenanceService {
    fun getAllMaintenances(
        vehicleId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?,
        status: String?,
        pageable: Pageable,
    ): Page<MaintenanceDTO>

    fun getMaintenanceById(vehicleId: Long, maintenanceId: Long): MaintenanceDTO
    fun createMaintenance(
        vehicleId: Long,
        @Valid maintenanceDTO: MaintenanceDTO
    ): MaintenanceResponseDTO
    fun updateMaintenance(vehicleId: Long, maintenanceId: Long, @Valid maintenanceDTO: MaintenanceDTO): MaintenanceDTO
    //fun createVehicleProblem(vehicleId: Long, @Valid maintenanceDTO: MaintenanceDTO, issue: String): MutableList<ReservationCreateDTO>
}
