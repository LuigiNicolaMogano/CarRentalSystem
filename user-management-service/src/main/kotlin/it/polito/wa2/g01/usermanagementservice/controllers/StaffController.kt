package it.polito.wa2.g01.usermanagementservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO
import it.polito.wa2.g01.usermanagementservice.services.StaffService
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
@Tag(name="Staffs", description = "Endpoints for managing users as staff")
@RequestMapping("/api/v1/staff")
class StaffController(private val staffService: StaffService) {
    private val logger = LoggerFactory.getLogger(StaffController::class.java)

    @Operation(summary = "Create a new staff", description = "Creates a new staff and returns the created entity")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "staff created successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = StaffDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid input data",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "409", description = "Staff with this email already exists",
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
    fun createStaffUser(@Valid @RequestBody staffDTO: StaffDTO): StaffDTO {
        println("Creating staff with data: $staffDTO")

        logger.info("Creating staff with data: $staffDTO")
        return staffService.createStaffUser(staffDTO)
    }

    @Operation(summary = "Update an existing staff", description = "Updates an existing staff by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "staff updated successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = StaffDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid input data",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "404", description = "Staff member not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "409", description = "Staff member with this email already exists",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('STAFF')")
    fun updateStaffUser(@PathVariable @Parameter(description = "ID of the staff to update", example = "1")
                        id: Long,@RequestBody @Valid @Parameter(description = "Updated staff data", required = true)  staffDTO: StaffDTO): StaffDTO {
        logger.info("Updating staff with ID: $id, with new data: $staffDTO")
        return staffService.updateStaffUser(id, staffDTO)
    }

    @Operation(summary = "Delete a staff", description = "Deletes a staff by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "staff deleted successfully"),
            ApiResponse(responseCode = "404", description = "Staff member not found",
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
    fun deleteStaffUser(@PathVariable @Parameter(description = "ID of the staff to delete", example = "1") id: Long) : ResponseEntity<Map<String, String>> {
        logger.info("Deleting staff with ID: $id")
        staffService.deleteStaffUser(id)
        return ResponseEntity.ok(mapOf("message" to "Staff member deleted successfully"))
    }

    @Operation(
        summary = "Get the profile of the authenticated staff",
        description = "Returns the profile details of the currently authenticated staff"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Profile returned successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = StaffDTO::class))]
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
    @PreAuthorize("hasRole('STAFF')")
    fun getAuthenticatedStaffProfile(authentication: Authentication?): ResponseEntity<StaffDTO> {
        logger.info("[getAuthenticatedStaffProfile] Fetching profile for authenticated staff")

        val email = (authentication?.principal as? Jwt)?.getClaimAsString("email")
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "Email not found in token") as Throwable

        val staff = staffService.getStaffByEmail(email)
        logger.info("[getAuthenticatedStaffProfile] Successfully fetched profile for email={}", email)
        return ResponseEntity.ok(staff)
    }
}
