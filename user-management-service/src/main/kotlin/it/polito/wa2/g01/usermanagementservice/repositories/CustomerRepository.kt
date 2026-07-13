package it.polito.wa2.g01.usermanagementservice.repositories

import it.polito.wa2.g01.usermanagementservice.entities.Customer
import org.springframework.data.jpa.repository.JpaRepository

interface CustomerRepository : JpaRepository<Customer, Long> {
    fun findByEmail(email: String): Customer?
}