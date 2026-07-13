package it.polito.wa2.g01.usermanagementservice.repositories

import it.polito.wa2.g01.usermanagementservice.entities.FleetManager
import org.springframework.data.jpa.repository.JpaRepository

interface FleetManagerRepository: JpaRepository<FleetManager, Long> {
    fun findByEmail(email: String): FleetManager?
}