package it.polito.wa2.g01.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.reservationservice.dtos.*
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.MaintenanceService
import it.polito.wa2.g01.reservationservice.services.ReservationService
import it.polito.wa2.g01.reservationservice.utils.parseSort
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.time.LocalDate
import java.time.LocalDateTime


@RestController
@RequestMapping("/api/v1/vehicles/{vehicleId}/maintenances")
@Tag(name="Maintenances", description = "Endpoints for managing maintenances")
class MaintenanceController(
    private val maintenanceService: MaintenanceService,
    private val reservationService: ReservationService
) {
    private val logger = LoggerFactory.getLogger(MaintenanceController::class.java)

    @Operation(
        summary = "Get all maintenance records for a specific vehicle",
        description = "Returns a list of maintenance records for the given vehicle id")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "List of maintenance records retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = MaintenanceDTO::class)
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
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('service_account_reservation')")
    fun getAllMaintenances(
        @PathVariable vehicleId: Long,
        @RequestParam(required = false) startDate: LocalDate?,
        @RequestParam(required = false) endDate: LocalDate?,
        @RequestParam(required = false) status: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String
       ): Page<MaintenanceDTO> {

        logger.info("[getAllMaintenances] Attempt to retrieve all maintenances")
        if (startDate != null && endDate != null && (startDate.isAfter(endDate) || startDate.isEqual(endDate))) {
            logger.warn("[getAllMaintenances] Invalid date range, startDate is after endDate.")
            throw InvalidDateRangeException()
        }

        status?.let {
            try {
                MaintenanceStatus.valueOf(it.uppercase())
            } catch (e: IllegalArgumentException) {
                logger.warn("[getAllMaintenances] Invalid status value: $status")
                throw InvalidStatusException(status)
            }
        }

        val (sortBy, direction) = parseSort(sort)

        val pageable = PageRequest.of(page, size, Sort.by(direction, sortBy))

        logger.info("[getAllMaintenances] Maintenances have been successfully retrieved")
        return maintenanceService.getAllMaintenances(
            vehicleId, startDate, endDate, status, pageable
        )
    }


    @Operation(
        summary = "Get a specific maintenance record",
        description = "Returns the maintenance record for the given vehicle and maintenance id")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Maintenance record retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = MaintenanceDTO::class)
                )]
            ),
            ApiResponse(responseCode = "404", description = "Maintenance record not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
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
    @GetMapping("/{maintenanceId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF')")
    fun getMaintenanceById(@PathVariable vehicleId: Long, @PathVariable maintenanceId: Long): MaintenanceDTO {
        logger.info("[getMaintenanceById] Fetching maintenance with id $maintenanceId")
        return  maintenanceService.getMaintenanceById(vehicleId, maintenanceId)
    }



    @Operation(
        summary = "Create a new maintenance record",
        description = "Adds a new maintenance record for the specified vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Maintenance record created successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = MaintenanceDTO::class)
                )]
            ),
            ApiResponse(responseCode = "400", description = "Invalid request body",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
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
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    fun createMaintenance(@PathVariable vehicleId: Long, @Valid @RequestBody maintenanceDTO: MaintenanceDTO): ResponseEntity<MaintenanceResponseDTO> {
        logger.info("[createMaintenance] Request to create a maintenance record for vehicle with ID: $vehicleId")
        if ((maintenanceDTO.endDate?.compareTo(maintenanceDTO.startDate) ?: 1) < 0) {
            logger.warn("[createMaintenance] Date range is invalid")
            throw InvalidDateRangeException()
        }
        val created = maintenanceService.createMaintenance(vehicleId, maintenanceDTO)

        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("{id}")
            .buildAndExpand(created.maintenance.id)
            .toUri()

        logger.info("[createMaintenance] Maintenance record has been successfully created for vehicle with ID: $vehicleId")

        return ResponseEntity.created(location).body(created)
    }



    @Operation(
        summary = "Update an existing maintenance record",
        description = "Updates the details of a maintenance record for the specified vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Maintenance record updated successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = MaintenanceDTO::class)
                )]
            ),
            ApiResponse(responseCode = "404", description = "Maintenance record not found",
                content = [Content(
                    mediaType = "application/problem+json",
                    schema = Schema(implementation = ProblemDetail::class)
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
    @PutMapping("/{maintenanceId}")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    fun updateMaintenance(@PathVariable vehicleId: Long,  @PathVariable maintenanceId: Long,@Valid @RequestBody maintenanceDTO: MaintenanceDTO): ResponseEntity<MaintenanceDTO> {
        if ((maintenanceDTO.endDate?.compareTo(maintenanceDTO.startDate) ?: 1) < 0) {
            logger.warn("[updateMaintenance] Date range is invalid.")
            throw InvalidDateRangeException()
        }
        logger.info("[updateMaintenance] Request to update maintenance record with ID: $maintenanceId for vehicle with ID: $vehicleId")
        val updated = maintenanceService.updateMaintenance(vehicleId, maintenanceId, maintenanceDTO)
        logger.info("[updateMaintenance] Maintenance record with ID: $maintenanceId for vehicle with ID: $vehicleId has been successfully updated")
        return ResponseEntity.ok(updated)
    }


    /*@GetMapping("/problem")
    fun handleVehicleProblem(
        @RequestParam vehicleId: Long,
        @RequestParam maintenanceDTO: MaintenanceDTO,
        @RequestParam(required = false) issue: String
    ): ResponseEntity<MutableList<ReservationCreateDTO>> {
        logger.info(
            "[handleVehicleProblem] vehicleId={}, start={}, end={}, issue={}",
            vehicleId, maintenanceDTO.startDate, maintenanceDTO.endDate, issue
        )
        val results = maintenanceService.createVehicleProblem(
            vehicleId, maintenanceDTO, issue
        )
        return ResponseEntity.ok(results)
    }*/

}