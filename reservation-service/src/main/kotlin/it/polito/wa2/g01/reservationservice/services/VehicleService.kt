package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.entities.VehicleStatus
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

@Service
@Validated
interface VehicleService {

    fun getAllVehicles(
        availability: VehicleStatus?, //desired status
        kilometersTravelled: Long?,
        remainingFuel: Double?,
        totalFuel: Double?,
        modelId: Long?,
        pageable: Pageable
    ): Page<VehicleDTO>

    fun getVehicleById(id: Long): VehicleDTO
    fun addVehicle(@Valid vehicleDTO: VehicleDTO): VehicleDTO
    fun updateVehicleById(id: Long, @Valid vehicleDTO: VehicleDTO): VehicleDTO?
    fun deleteVehicleById(id: Long)

    fun getCurrentStatus(id: Long): VehicleStatus
    fun findAvailableVehicles(startDate: LocalDateTime, endDate: LocalDateTime, model: String?, pageable: Pageable): Page<VehicleDTO>
}