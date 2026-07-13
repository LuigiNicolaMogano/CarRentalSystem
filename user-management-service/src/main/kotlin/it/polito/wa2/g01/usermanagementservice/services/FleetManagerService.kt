package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import org.springframework.stereotype.Service

@Service

interface FleetManagerService {
    fun createFleetManager(fleetManagerDTO: FleetManagerDTO): FleetManagerDTO
    fun updateFleetManager(id: Long, fleetManagerDTO: FleetManagerDTO): FleetManagerDTO
    fun deleteFleetManager(id: Long)
    fun getFleetManagerByEmail(email: String): FleetManagerDTO
}