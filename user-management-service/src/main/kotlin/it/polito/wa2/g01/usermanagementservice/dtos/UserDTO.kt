package it.polito.wa2.g01.usermanagementservice.dtos

import it.polito.wa2.g01.usermanagementservice.entities.User
import java.time.LocalDate

open class UserDTO (
    open var id: Long = 0L,
    open var firstName: String? = null,
    open var lastName: String? = null,
    open var email: String? = null,
    open var phone: String? = null,
    open var birthDate: LocalDate = LocalDate.now()
)

fun User.toUserDTO(): UserDTO = UserDTO(
    id = this.getId() ?: 0L,
    email = this.email,
    firstName = this.firstName,
    lastName = this.lastName,
    phone = this.phone,
    birthDate = this.birthDate
)

fun UserDTO.toUserEntity(): User = User(
    email = this.email ?: "",
    firstName = this.firstName ?: "",
    lastName = this.lastName ?: "",
    phone = this.phone ?: "",
    birthDate = this.birthDate
)
