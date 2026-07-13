package it.polito.wa2.g01.usermanagementservice.entities

import jakarta.persistence.*
import java.time.LocalDate


@Entity
@DiscriminatorValue("FLEET_MANAGER")
class FleetManager (

    email: String,
    firstName: String,
    lastName: String,
    phone: String,
    birthDate: LocalDate,

    var position: String = "",
    var hiredDate: LocalDate ? = null
) : User(email, firstName, lastName, phone, birthDate)

