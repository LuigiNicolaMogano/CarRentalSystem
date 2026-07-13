package it.polito.wa2.g01.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.services.CarModelService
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

@RestController
@RequestMapping("/api/v1/models")
@Tag(name="Car models", description = "Endpoints for managing car models")
class CarModelController(private val carModelService: CarModelService) {

    private val logger = LoggerFactory.getLogger(CarModelController::class.java)

    @Operation(
        summary = "Get all car models",
        description = "Returns a list of all car models"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarModelDTO::class)
            )]
        )
    ])
    @GetMapping("/")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER')")
    fun getAllModels(
        @RequestParam(required = false) airConditioning: Boolean?,
        @RequestParam(required = false) brand: String?,
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) dailyPrice: Double?,
        @RequestParam(required = false) doorNumber: Int?,
        @RequestParam(required = false) drivetrain: Drivetrain?,
        @RequestParam(required = false) engineType: EngineType?,
        @RequestParam(required = false) infotainmentOptions: String?,
        @RequestParam(required = false) luggageCapacity: Int?,
        @RequestParam(required = false) model: String?,
        @RequestParam(required = false) modelYear: Int?,
        @RequestParam(required = false) motorDisplacement: Int?,
        @RequestParam(required = false) safetyFeatures: String?,
        @RequestParam(required = false) seatingCapacity: Int?,
        @RequestParam(required = false) segment: String?,
        @RequestParam(required = false) transmissionType: TransmissionType?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String
    ): Page<CarModelDTO> {
        if (dailyPrice != null && dailyPrice < 0) {
            logger.warn("[getAllModels] Daily price must not be negative")
            throw IllegalArgumentException("Daily price must not be negative")
        }
        if (doorNumber != null && doorNumber <= 0) {
            logger.warn("[getAllModels] Door number must be greater than zero")
            throw IllegalArgumentException("Door number must be greater than zero")
        }
        if (luggageCapacity != null && luggageCapacity < 0) {
            logger.warn("[getAllModels] Luggage capacity must not be negative")
            throw IllegalArgumentException("Luggage capacity must not be negative")
        }
        if (modelYear != null && (modelYear < 1886 || modelYear > 2100)) {
            logger.warn("[getAllModels] Model year must be between 1886 and 2100")
            throw IllegalArgumentException("Model year must be between 1886 and 2100")
        }
        if (motorDisplacement != null && motorDisplacement < 0) {
            logger.warn("[getAllModels] Motor displacement must not be negative")
            throw IllegalArgumentException("Motor displacement must not be negative")
        }
        if (seatingCapacity != null && seatingCapacity <= 0) {
            logger.warn("[getAllModels] Seating capacity must be greater than zero")
            throw IllegalArgumentException("Seating capacity must be greater than zero")
        }

        if (page < 0) {
            logger.warn("[getAllModels] Page index cannot be negative")
            throw IllegalArgumentException("Page index must be non-negative")
        }

        if (size <= 0) {
            logger.warn("[getAllModels] Page size must be greater than zero")
            throw IllegalArgumentException("Page size must be greater than zero")
        }

        val (sortBy, direction) = parseSort(sort)

        val pageable = PageRequest.of(page, size, Sort.by(direction, sortBy))

        return carModelService.getAllModels(
            airConditioning, brand, category, dailyPrice, doorNumber, drivetrain,
            engineType, infotainmentOptions, luggageCapacity, model, modelYear,
            motorDisplacement, safetyFeatures, seatingCapacity, segment, transmissionType, pageable
        )
    }



    @Operation(
        summary = "Get a car model by id",
        description = "Returns a JSON description of the specified model given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Car model properly retrieved",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarModelDTO::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Car model not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation = ProblemDetail::class)
            )]
        ),
    ])
    @GetMapping("/{carModelId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER') or hasRole('STAFF')")
    fun getModelById(@PathVariable carModelId: Long): CarModelDTO{
        logger.info("[getModelById] Fetching car model with ID={}", carModelId)
        return carModelService.getCarModelById(carModelId)
    }




    @Operation(
        summary = "Create a new car model",
        description = "Adds a new car model to the system")
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Car model created successfully",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarModelDTO::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
        ApiResponse(responseCode = "409", description = "Conflict request: model and brand already exist",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        )
    ])
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER')")
    fun createModel(@Valid @RequestBody carModelDTO: CarModelDTO): ResponseEntity<CarModelDTO> {
        logger.info("[createModel] Request to create a new car model with: ${carModelDTO.model} and brand ${carModelDTO.brand}")

        if (carModelDTO.dailyPrice < 0) {
            logger.warn("[createModel] Daily price must not be negative")
            throw IllegalArgumentException("Daily price must not be negative")
        }
        if (carModelDTO.doorNumber <= 0) {
            logger.warn("[createModel] Door number must be greater than zero")
            throw IllegalArgumentException("Door number must be greater than zero")
        }
        if (carModelDTO.luggageCapacity < 0) {
            logger.warn("[createModel] Luggage capacity must not be negative")
            throw IllegalArgumentException("Luggage capacity must not be negative")
        }
        if (carModelDTO.modelYear < 1886 || carModelDTO.modelYear > 2100) {
            logger.warn("[createModel] Model year must be between 1886 and 2100")
            throw IllegalArgumentException("Model year must be between 1886 and 2100")
        }
        if (carModelDTO.motorDisplacement < 0) {
            logger.warn("[createModel] Motor displacement must not be negative")
            throw IllegalArgumentException("Motor displacement must not be negative")
        }
        if (carModelDTO.seatingCapacity <= 0) {
            logger.warn("[createModel] Seating capacity must be greater than zero")
            throw IllegalArgumentException("Seating capacity must be greater than zero")
        }
        if (carModelDTO.description == "") {
            logger.warn("[createModel] Description must not be empty")
            throw IllegalArgumentException("Description must not be empty")
        }

        val created = carModelService.createModel(carModelDTO)

        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("{id}")
            .buildAndExpand(created.id)
            .toUri()

        logger.info("[createModel] Car model with ${carModelDTO.model} and ${carModelDTO.brand} has been successfully created.")
        return ResponseEntity.created(location).body(created)
    }




    @Operation(
        summary = "Update an existing car model",
        description = "Updates the details of an existing car model given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Car model updated successfully",
            content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = CarModelDTO::class)
            )]
        ),
        ApiResponse(responseCode = "404", description = "Car model not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
        ApiResponse(responseCode = "400", description = "Invalid request body",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
    ])
    @PutMapping("/{carModelId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER')")
    fun updateModel(@PathVariable carModelId: Long, @Valid @RequestBody carModelDTO: CarModelDTO): ResponseEntity<CarModelDTO> {
        logger.info("[updateModel] Request to update the details of the car model: ${carModelDTO.model}")
        val updated = carModelService.updateModel(carModelId, carModelDTO)
        logger.info("[updateModel] Car model with ${carModelDTO.model} has been successfully updated.")
        return ResponseEntity.ok(updated)
    }




    @Operation(
        summary = "Delete a car model",
        description = "Removes a car model from the system given its id")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Car model deleted successfully"),
        ApiResponse(responseCode = "404", description = "Car model not found",
            content = [Content(
                mediaType = "application/problem+json",
                schema = Schema(implementation =ProblemDetail::class)
            )]
        ),
    ])
    @DeleteMapping("/{carModelId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER')")
    fun deleteModel(@PathVariable carModelId: Long): ResponseEntity<Map<String, String>> {
        logger.info("[deleteModel] Request to delete car model with ID: $carModelId")
        carModelService.deleteModel(carModelId)
        logger.info("[deleteModel] Car model with ID: $carModelId has been successfully deleted.")
        return ResponseEntity.ok(mapOf("message" to "Car model deleted successfully"))
    }
}
