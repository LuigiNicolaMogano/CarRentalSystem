package it.polito.wa2.g01.reservationservice.dtos

import io.swagger.v3.oas.annotations.media.Schema
import it.polito.wa2.g01.reservationservice.entities.Note
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import java.time.LocalDateTime
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.validation.annotation.Validated

@Validated
data class NoteDTO(
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    val id: Long?,

    @field:NotBlank(message = "Note content cannot be empty")
    @field:Size(min = 1, max = 500, message = "Content must be between 1 and 500 characters")
    val content: String,

    @field:NotBlank(message = "Author cannot be empty")
    val author: String,

    @field:NotNull(message = "Date cannot be null")
    val date: LocalDateTime
)

fun Note.toDTO(): NoteDTO = NoteDTO(
    id = this.id,
    content = this.content,
    author = this.author,
    date = this.date
)

fun NoteDTO.toEntity(vehicle: Vehicle): Note = Note(
    content = this.content,
    author = this.author,
    date = this.date,
    vehicle = vehicle
)

