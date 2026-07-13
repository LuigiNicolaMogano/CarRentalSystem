package it.polito.wa2.g01.reservationservice.dtos

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

@Validated
data class NotificationDTO(
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    val id: Long?,

    @field:NotNull(message = "User ID cannot be null")
    val userId: Long,

    @field:NotBlank(message = "Message cannot be empty")
    val message: String,

    @field:NotNull(message = "Timestamp cannot be null")
    val timestamp: LocalDateTime
)

