package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import jakarta.validation.Valid
import org.springframework.stereotype.Service
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

@Service
@Validated
interface NoteService {
    fun getAllNotesByVehicleId(vehicleId: Long, author: String?, startDate: LocalDateTime?, pageable: Pageable): Page<NoteDTO>
    fun createNote(vehicleId: Long, @Valid noteDTO: NoteDTO): NoteDTO
}
