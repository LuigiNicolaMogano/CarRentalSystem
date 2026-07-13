package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.dtos.toEntity
import it.polito.wa2.g01.reservationservice.repositories.NoteRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import jakarta.validation.Valid
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime


@Service
@Primary
@Transactional
@Validated
class NoteServiceImpl(private val noteRepository: NoteRepository, private val vehicleRepository: VehicleRepository) : NoteService {

    private val logger = LoggerFactory.getLogger(NoteServiceImpl::class.java)

    override fun getAllNotesByVehicleId(vehicleId: Long, author: String?, startDate: LocalDateTime?, pageable: Pageable): Page<NoteDTO> {

        if (!vehicleRepository.existsById(vehicleId)) {
            logger.warn("[getAllNotesByVehicleId] Vehicle with ID: $vehicleId not found")
            throw VehicleNotFoundException(vehicleId)
        } else {
            val notes = noteRepository.findNotesByFilters(vehicleId, author, startDate, pageable).map { it.toDTO() }
            logger.info("[getAllNotesByVehicleId] Notes for vehicle with ID: $vehicleId has been successfully retrieved: ${notes.content.size} ")
            return notes
        }

    }



    override fun createNote(vehicleId: Long, @Valid noteDTO: NoteDTO): NoteDTO {

        logger.info("[createNote] Attempting to retrieve vehicle with ID: $vehicleId")
        val vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow {
                logger.warn("[createNote] Vehicle with ID: $vehicleId not found, cannot create notes")
                VehicleNotFoundException(vehicleId)
            }

        logger.info("[createNote] Vehicle with ID: $vehicleId Successfully retrieved, you can create a note")

        val savedNote = noteRepository.save(noteDTO.toEntity(vehicle)).toDTO()
        logger.info("[createNote] New note for vehicle ID: $vehicleId has been successfully created")
        return savedNote
    }
}
