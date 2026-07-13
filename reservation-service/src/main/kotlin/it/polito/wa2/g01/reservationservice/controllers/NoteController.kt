package it.polito.wa2.g01.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.reservationservice.services.NoteService
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.utils.parseSort
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/v1/vehicles/{vehicleId}/notes")
@Tag(name="Notes", description = "Endpoints for managing notes")
class NoteController(
    private val noteService: NoteService,
    private val vehicleRepository: VehicleRepository
) {

    private val logger = LoggerFactory.getLogger(NoteController::class.java)

    @Operation(
        summary = "Get all notes for a specific vehicle",
        description = "Returns a list of all notes associated with the specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "List of notes retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = NoteDTO::class)
                )]
            ),
            ApiResponse(responseCode = "404", description = "Vehicle not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
                )]
            ),
        ]
    )
    @GetMapping("/")
    @PreAuthorize("hasRole('MANAGER') OR hasRole('FLEET_MANAGER') or hasRole('STAFF')")
    fun getAllNotesByVehicleId(
        @PathVariable vehicleId: Long,
        @RequestParam(required = false) author: String?,
        @RequestParam(required = false) date: LocalDateTime?,

        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String
    ): Page<NoteDTO> {
        logger.info("[getAllNotesByVehicleId] Attempt to retrieve all notes for the vehicle with id: $vehicleId")
        val (sortBy, direction) = parseSort(sort)

        val pageable = PageRequest.of(page, size, Sort.by(direction, sortBy))

        logger.info("[getAllNotesByVehicleId] Notes for vehicle ID: $vehicleId have been successfully retrieved")
        return noteService.getAllNotesByVehicleId(vehicleId, author, date, pageable)
    }

    @Operation(
        summary = "Create a new note",
        description = "Adds a new note for the specified vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Note created successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = NoteDTO::class)
                )]
            ),
            ApiResponse(responseCode = "400", description = "Invalid request body",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation =ProblemDetail::class)
                )]
            ),
            ApiResponse(responseCode = "404", description = "Vehicle not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation =ProblemDetail::class)
                )]
            ),
        ]
    )
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER') OR hasRole('FLEET_MANAGER')")
    fun createNote(
        @PathVariable vehicleId: Long,
        @Valid @RequestBody noteDTO: NoteDTO
    ): ResponseEntity<NoteDTO> {
        logger.info("Request to create a new note for vehicle ID: $vehicleId")
        val vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow {
                logger.warn("Vehicle with ID: $vehicleId not found, cannot create note")
                VehicleNotFoundException(vehicleId)
            }
        val createdNote = noteService.createNote(vehicle.id, noteDTO)

        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("{id}")
            .buildAndExpand(createdNote.id)
            .toUri()

        logger.info("Note for vehicle ID: $vehicleId with note ID: ${createdNote.id} has been successfully created")
        return ResponseEntity.created(location).body(createdNote)
    }
}
