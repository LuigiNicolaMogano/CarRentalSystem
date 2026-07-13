package it.polito.wa2.g01.usermanagementservice.entities

import jakarta.persistence.*
import java.time.LocalDate


@Entity
@DiscriminatorValue("MANAGER")
class Manager (
    email: String,
    firstName: String,
    lastName: String,
    phone: String,
    birthDate: LocalDate,

    var department: String = "", // Department the manager is responsible for (management, sales, etc.)
    var position: String = "",
    var hiredDate: LocalDate ? = null

): User(email, firstName, lastName, phone, birthDate)