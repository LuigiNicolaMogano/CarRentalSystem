package it.polito.wa2.g01.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.entities.VehicleStatus
import it.polito.wa2.g01.reservationservice.services.VehicleService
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/v1/vehicles")
@Tag(name="Vehicles", description = "Endpoints for managing vehicles")
class VehicleController (private val vehicleService: VehicleService) {

    private val logger = LoggerFactory.getLogger(VehicleController::class.java)

    @Operation(
        summary = "Get all vehicles",
        description = "Returns a list of all vehicles")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List of all vehicles retrieved successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = VehicleDTO::class)
            )]
            ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )])
    ])
    @GetMapping("/")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER') or hasRole('service_account_reservation')")
    fun getAllVehicles(
        @RequestParam(required = false) availability: VehicleStatus?,
        @RequestParam(required = false) kilometersTravelled: Long?,
        @RequestParam(required = false) remainingFuel: Double?,
        @RequestParam(required = false) totalFuel: Double?,
        @RequestParam(required = false) modelId: Long?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String

    ): Page<VehicleDTO> {

        logger.info("[getAllVehicles] Fetching vehicles with filters: availability={}, km={}, remainingFuel={}, totalFuel={}, modelId={}, page={}, size={}", availability, kilometersTravelled, remainingFuel, totalFuel, modelId, page, size)

        if (kilometersTravelled != null && kilometersTravelled < 0) {
            logger.warn("[getAllVehicles] Vehicle controller: Kilometers travelled cannot be negative")
            throw IllegalArgumentException("Kilometers travelled cannot be negative")
        }

        if (remainingFuel != null && remainingFuel < 0.0) {
            logger.warn("[getAllVehicles] Vehicle controller: Remaining fuel cannot be negative")
            throw IllegalArgumentException("Remaining fuel cannot be negative")
        }

        if (totalFuel != null && totalFuel < 0.0) {
            logger.warn("[getAllVehicles] Vehicle controller: Total fuel cannot be negative")
            throw IllegalArgumentException("Total fuel cannot be negative")
        }

        if (page < 0) {
            logger.warn("[getAllVehicles] Vehicle controller: Page index cannot be negative")
            throw IllegalArgumentException("Page index must be non-negative")
        }

        if (size <= 0) {
            logger.warn("[getAllVehicles] Vehicle controller: Page size must be greater than zero")
            throw IllegalArgumentException("Page size must be greater than zero")
        }

        val (sortBy, direction) = parseSort(sort)

        val pageable = PageRequest.of(page, size, Sort.by(direction, sortBy))

        return vehicleService.getAllVehicles(
            availability, kilometersTravelled, remainingFuel, totalFuel, modelId, pageable
        )
    }



    @Operation(
        summary="Get vehicle by Id",
        description = "Returns a JSON description of the specified vehicle given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Vehicle properly retrieved",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = VehicleDTO::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Vehicle not found",
                content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
        )])
    ])
    @GetMapping("/{vehicleId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER')")
    fun getVehicleById(@PathVariable vehicleId:Long): VehicleDTO {
        logger.info("[getVehicleById] Fetching vehicle ID={}", vehicleId)
        return vehicleService.getVehicleById(vehicleId)
    }




    @Operation(
        summary = "Create new vehicle",
        description = "Adds a new vehicle to the system")
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Vehicle created successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = VehicleDTO::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )]),
        ApiResponse(responseCode = "409", description = "Conflict request body: licensePlate and vin already exist" ,
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
        )])
    ])
    @PostMapping("/")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    fun addVehicle(@Valid @RequestBody vehicleDTO: VehicleDTO): ResponseEntity<VehicleDTO> {
        logger.info("[addVehicle] Request to add a new vehicle with license plate: ${vehicleDTO.licensePlate} and VIN: ${vehicleDTO.vin}")
        logger.info("[addVehicle] VEHICLE: $vehicleDTO")
        if (vehicleDTO.kilometersTravelled < 0) {
            logger.warn("[addVehicle] addVehicle: Kilometers travelled cannot be negative")
            throw IllegalArgumentException("Kilometers travelled cannot be negative")
        }

        if (vehicleDTO.remainingFuel < 0.0) {
            logger.warn("[addVehicle] Remaining fuel cannot be negative")
            throw IllegalArgumentException("Remaining fuel cannot be negative")
        }

        if (vehicleDTO.totalFuel < 0.0) {
            logger.warn("[addVehicle] Total fuel cannot be negative")
            throw IllegalArgumentException("Total fuel cannot be negative")
        }

        if (vehicleDTO.licensePlate.isBlank() || vehicleDTO.licensePlate.length < 2 || vehicleDTO.licensePlate.length > 15) {
            logger.warn("[addVehicle] License plate cannot be blank and must be between 2 and 15 characters")
            throw IllegalArgumentException("License plate cannot be blank and must be between 2 and 15 characters")
        }

        if (vehicleDTO.vin.isBlank() || vehicleDTO.vin.length != 17) {
            logger.warn("[addVehicle] VIN cannot be blank and must be 17 characters")
            throw IllegalArgumentException("VIN cannot be blank and must be 17 characters")
        }

        val createdVehicle = vehicleService.addVehicle(vehicleDTO)

        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("{id}")
            .buildAndExpand(createdVehicle.id)
            .toUri()

        logger.info("[addVehicle] Vehicle with license plate: ${vehicleDTO.licensePlate} and VIN: ${vehicleDTO.vin} has been successfully created")

        return ResponseEntity.created(location).body(createdVehicle)
    }




    @Operation(
        summary = "Update existing vehicle",
        description = "Updates the details of an existing vehicle given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Vehicle updated successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = VehicleDTO::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Vehicle not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
        )]),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]),
    ])
    @PutMapping("/{vehicleId}")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    fun updateVehicleById(@PathVariable vehicleId:Long, @Valid @RequestBody vehicleDTO: VehicleDTO): ResponseEntity<VehicleDTO> {

        if (vehicleDTO.kilometersTravelled < 0) {
            logger.warn("[updateVehicleById] Kilometers travelled cannot be negative")
            throw IllegalArgumentException("Kilometers travelled cannot be negative")
        }

        if (vehicleDTO.remainingFuel < 0.0) {
            logger.warn("[updateVehicleById] Remaining fuel cannot be negative")
            throw IllegalArgumentException("Remaining fuel cannot be negative")
        }

        if (vehicleDTO.totalFuel < 0.0) {
            logger.warn("[updateVehicleById] Total fuel cannot be negative")
            throw IllegalArgumentException("Total fuel cannot be negative")
        }

        if (vehicleDTO.licensePlate.isBlank() && vehicleDTO.licensePlate.length>=2 && vehicleDTO.licensePlate.length<=15) {
            logger.warn("[updateVehicleById] License plate cannot be blank")
            throw IllegalArgumentException("License plate cannot be blank")
        }

        if (vehicleDTO.vin.isBlank() && vehicleDTO.vin.length==17) {
            logger.warn("[updateVehicleById] Vin cannot be blank")
            throw IllegalArgumentException("VIN cannot be blank")
        }
        logger.info("[updateVehicleById] Request to update vehicle with ID: $vehicleId")
        val updateVe = vehicleService.updateVehicleById(vehicleId, vehicleDTO)
        logger.info("[updateVehicleById] Vehicle with ID: $vehicleId has been successfully updated")
        return ResponseEntity.ok().body(updateVe)
    }




    @Operation(
        summary = "Delete a vehicle",
        description = "Removes a vehicle from the system given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Vehicle deleted successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = Map::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Vehicle not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
    ])
    @DeleteMapping("/{vehicleId}")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    fun deleteVehicleById(@PathVariable vehicleId:Long): ResponseEntity<Map<String, String>> {
        logger.info("[deleteVehicleById] Request to delete vehicle with ID: $vehicleId")
        vehicleService.deleteVehicleById(vehicleId)
        logger.info("[deleteVehicleById] Vehicle with ID: $vehicleId has been successfully deleted")
        return ResponseEntity.ok(mapOf("message" to "Vehicle deleted successfully"))
    }


    @Operation(
        summary = "Get all available vehicles",
        description = "Returns a list of all available vehicles")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List of all available vehicles retrieved successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = VehicleDTO::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid date range",
        content = [Content(
            mediaType = "application/problem+json",
            schema = Schema(implementation = ProblemDetail::class)
        )])
        ])
    @GetMapping("/available-vehicles")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER')")
    fun findAvailableVehicles(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDateTime,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDateTime,
        @RequestParam(required = false) model: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
    ): Page<VehicleDTO> {
        logger.info("[findAvailableVehicles] Fetching available vehicles between {} and {}", from, to)

        if (page < 0) {
            logger.warn("[findAvailableVehicles] Vehicle controller: Page index cannot be negative")
            throw IllegalArgumentException("Page index must be non-negative")
        }

        if (size <= 0) {
            logger.warn("[findAvailableVehicles] Vehicle controller: Page size must be greater than zero")
            throw IllegalArgumentException("Page size must be greater than zero")
        }


        if (from.isEqual(to)) {
            logger.warn("[findAvailableVehicles] Invalid date range: 'from' date is equal to 'to' date")
            throw IllegalArgumentException("Start date and end date must be different")
        }

        if (from.isAfter(to)) {
            logger.warn("[findAvailableVehicles] Invalid date range: 'from' date is after 'to' date")
            throw IllegalArgumentException("Start date must be before to the end date")
        }

        val now = LocalDateTime.now()
        if (from.isBefore(now) || to.isBefore(now)) {
            logger.warn("[findAvailableVehicles] Date range is in the past: from = $from, to = $to")
            throw IllegalArgumentException("Start date and the end date must be in the future")
        }

        val pageable = PageRequest.of(page, size)

        return vehicleService.findAvailableVehicles(from, to, model, pageable)
    }


    @Operation(
        summary = "Get the current status of a vehicle",
        description = "Returns the current availability status of a vehicle (AVAILABLE, RENTED, or MAINTENANCE) checking its reservations and maintenances"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Vehicle status retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = VehicleStatus::class)
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Vehicle not found",
                content = [Content(
                    mediaType = "application/problem+json"
                )]
            )
        ]
    )
    @GetMapping("/{id}/status")
    @PreAuthorize("hasRole('FLEET_MANAGER') or hasRole('STAFF')")
    fun getVehicleStatus(@PathVariable id: Long): ResponseEntity<VehicleStatus> {
        return try {
            val status = vehicleService.getCurrentStatus(id)
            ResponseEntity.ok(status)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        }
    }
    


}