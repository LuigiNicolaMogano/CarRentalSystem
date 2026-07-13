package it.polito.wa2.g01.usermanagementservice.dtos

import io.swagger.v3.oas.annotations.media.Schema
import it.polito.wa2.g01.usermanagementservice.entities.Customer
import jakarta.validation.constraints.*
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.validation.annotation.Validated
import java.time.LocalDate

@Validated
data class CustomerDTO (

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




    //@field:Size(max = 255, message = "Preferences must be at most 255 characters")
    var preferences: String? = null,

    //@field:NotNull(message = "Eligibility must be specified")
    var eligibility: Boolean ? = null,

    @field:DecimalMin(value = "0.0", inclusive = true, message = "Reliability score must be non-negative")
    @field:DecimalMax(value = "5.0", message = "Reliability score cannot exceed 5.0")
    var avgReliabilityScore: Double = 3.0
) : UserDTO(id, email, firstName, lastName, phone, birthDate)



fun Customer.toCustomerDTO() = CustomerDTO(
    id = this.getId() ?: 0L,
    firstName = this.firstName,
    lastName = this.lastName,
    email = this.email,
    phone = this.phone,
    birthDate = this.birthDate,
    preferences = this.preferences,
    eligibility = this.eligibility,
    avgReliabilityScore = this.avgReliabilityScore
)


fun CustomerDTO.toCustomerEntity(): Customer {
    return Customer(
        email = this.email ?: "",
        firstName = this.firstName ?: "",
        lastName = this.lastName ?: "",
        phone = this.phone ?: "",
        birthDate = this.birthDate,
        preferences = this.preferences ?: "",
        eligibility = this.eligibility,
        avgReliabilityScore = this.avgReliabilityScore
    )
}


data class RatingRequest(val rating: Double)



