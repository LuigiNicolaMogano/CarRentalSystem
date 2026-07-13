package it.polito.wa2.g01.usermanagementservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import it.polito.wa2.g01.usermanagementservice.services.FleetManagerService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@Tag(name="Fleet managers", description = "Endpoints for managing users as fleet manager")
@RequestMapping("/api/v1/fleetmanagers")
class FleetManagerController(private val fleetManagerService: FleetManagerService) {

    private val logger = LoggerFactory.getLogger(FleetManagerController::class.java)

    @Operation(summary = "Create a new fleet manager", description = "Creates a new fleet manager and returns the created entity")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "fleet manager created successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = FleetManagerDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid input data",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "409", description = "Fleet Manager with this email already exists",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @PostMapping("/")
    @PreAuthorize("hasRole('MANAGER')")
    fun createFleetManager(@Valid @RequestBody fleetManagerDTO: FleetManagerDTO): FleetManagerDTO {
        logger.info("Creating fleet manager with data: $fleetManagerDTO")
        return fleetManagerService.createFleetManager(fleetManagerDTO)
    }

    @Operation(summary = "Update an existing fleetmanager", description = "Updates an existing fleetmanager by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "fleetmanager updated successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = FleetManagerDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid input data",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "404", description = "Fleet Manager not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "409", description = "Fleet Manager with this email already exists",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('FLEET_MANAGER')")
    fun updateFleetManager(@PathVariable @Parameter(description = "ID of the fleet manager to update", example = "1")
                           id: Long,@RequestBody @Valid @Parameter(description = "Updated fleet manager data", required = true) fleetManagerDTO: FleetManagerDTO): FleetManagerDTO{
        logger.info("Updating fleet manager with ID: $id, with new data: $fleetManagerDTO")
        return fleetManagerService.updateFleetManager(id, fleetManagerDTO)
    }

    @Operation(summary = "Delete a fleet manager", description = "Deletes a fleet manager by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "fleet manager deleted successfully"),
            ApiResponse(responseCode = "404", description = "Fleet Manager not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    fun deleteFleetManager(@PathVariable @Parameter(description = "ID of the fleet manager to delete", example = "1") id: Long) : ResponseEntity<Map<String, String>> {
        logger.info("Deleting fleet manager with ID: $id")
        fleetManagerService.deleteFleetManager(id)
        return ResponseEntity.ok(mapOf("message" to "Fleet Manager deleted successfully"))
    }

    @Operation(
        summary = "Get the profile of the authenticated fleet manager",
        description = "Returns the profile details of the currently authenticated fleet manager"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Profile returned successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = FleetManagerDTO::class))]
            ),
            ApiResponse(responseCode = "403", description = "Access forbidden",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @GetMapping("/profile")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    fun getAuthenticatedFleetManagerProfile(authentication: Authentication?): ResponseEntity<FleetManagerDTO> {
        logger.info("[getAuthenticatedFleetManagerProfile] Fetching profile for authenticated fleet manager")

        val email = (authentication?.principal as? Jwt)?.getClaimAsString("email")
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "Email not found in token") as Throwable

        val fleet = fleetManagerService.getFleetManagerByEmail(email)
        logger.info("[getAuthenticatedFleetManagerProfile] Successfully fetched profile for email={}", email)
        return ResponseEntity.ok(fleet)
    }

}

