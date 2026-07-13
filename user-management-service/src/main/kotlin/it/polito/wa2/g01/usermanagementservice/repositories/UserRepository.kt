package it.polito.wa2.g01.usermanagementservice.repositories

import it.polito.wa2.g01.usermanagementservice.entities.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, Long> {

    override fun findAll(): List<User>
    override fun findById(id: Long): Optional<User>
}