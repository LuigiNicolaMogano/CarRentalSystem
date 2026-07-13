package it.polito.wa2.g01.usermanagementservice.dtos

import io.swagger.v3.oas.annotations.media.Schema
import it.polito.wa2.g01.usermanagementservice.entities.FleetManager
import jakarta.validation.constraints.*
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.validation.annotation.Validated
import java.time.LocalDate

@Validated
data class FleetManagerDTO(

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    override var id: Long = 0L,

    @field:NotBlank(message = "First name must not be blank")
    @field:Size(max = 50, message = "First name must be at most 50 characters")
    override var firstName: String? = "",

    @field:NotBlank(message = "Last name must not be blank")
    @field:Size(max = 50, message = "Last name must be at most 50 characters")
    override var lastName: String? = "",

    @field:NotBlank(message = "Email must not be blank")
    @field:Email(message = "Email should be valid")
    override var email: String? = "",

    @field:NotBlank(message = "Phone number must not be blank")
    override var phone: String?,

    @field:NotNull(message = "Birth date must not be null")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @field:Past(message = "Birth date must be in the past")
    override var birthDate: LocalDate = LocalDate.now(),


    var position: String? = null,

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    var hiredDate: LocalDate? = null,
) : UserDTO(id,firstName, lastName,email, phone, birthDate)


fun FleetManager.toFleetManagerDTO(): FleetManagerDTO {
    return FleetManagerDTO(
        id = this.getId() ?: 0L,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        phone = this.phone,
        birthDate = this.birthDate,
        position = this.position,
        hiredDate = this.hiredDate
    )
}


fun FleetManagerDTO.toFleetManagerEntity(): FleetManager {
    return FleetManager(
        email = this.email ?: "",
        firstName = this.firstName ?: "",
        lastName = this.lastName ?: "",
        phone = this.phone ?: "",
        birthDate = this.birthDate,
        position = this.position ?: "",
        hiredDate = this.hiredDate  ?: LocalDate.now()
    )
}


