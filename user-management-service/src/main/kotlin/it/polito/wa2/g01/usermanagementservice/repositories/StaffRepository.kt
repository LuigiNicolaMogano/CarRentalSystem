package it.polito.wa2.g01.usermanagementservice.repositories

import it.polito.wa2.g01.usermanagementservice.entities.Staff
import org.springframework.data.jpa.repository.JpaRepository

interface StaffRepository: JpaRepository<Staff, Long> {
    fun findByEmail(email: String): Staff?
}