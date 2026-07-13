package it.polito.wa2.g01.usermanagementservice.entities

import jakarta.persistence.*
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

enum class UserType {
    CUSTOMER, STAFF, FLEET_MANAGER, MANAGER
}


@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
class User (
    @Column(unique = true, nullable = false, length = 1024)
    var email: String,

    @NotNull
    var firstName: String,

    @NotNull
    var lastName: String,

    var phone: String,

    @NotNull
    var birthDate: LocalDate = LocalDate.now()
) : EntityBase<Long> ()


