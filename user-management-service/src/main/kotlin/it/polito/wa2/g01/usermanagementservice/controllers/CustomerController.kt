package it.polito.wa2.g01.usermanagementservice.controllers

import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.services.CustomerService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.usermanagementservice.dtos.RatingRequest
import jakarta.validation.Valid

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException


@RestController
@Tag(name="Customers", description = "Endpoints for managing users as customer")
@RequestMapping("/api/v1/customers")
class CustomerController(
    private val customerService: CustomerService
) {

    private val logger = LoggerFactory.getLogger(CustomerController::class.java)

    @Operation(summary = "Create a new customer", description = "Creates a new customer and returns the created entity")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Customer created successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = CustomerDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid input data",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "409", description = "Customer with this email already exists",
            content = [
                Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ProblemDetail::class)
                )
            ])
        ]
    )
    @PostMapping("/")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun createCustomer(
        @Valid @RequestBody
        customerDTO: CustomerDTO
    ): CustomerDTO {
        // Log the incoming request body
        logger.info("Creating customer with data: $customerDTO")

        return customerService.createCustomer(customerDTO)
    }

    @Operation(summary = "Update an existing customer", description = "Updates an existing customer by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Customer updated successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = CustomerDTO::class))]),
            ApiResponse(responseCode = "400", description = "Invalid input data",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "404", description = "Customer not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "409", description = "Customer with this email already exists",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun updateCustomer(
        @PathVariable
        @Parameter(description = "ID of the customer to update", example = "1")
        id: Long,
        @RequestBody @Valid
        @Parameter(description = "Updated customer data", required = true)
        updatedDTO: CustomerDTO
    ): CustomerDTO {
        // Log the incoming request for update
        logger.info("Updating customer with ID: $id, with new data: $updatedDTO")

        return customerService.updateCustomer(id, updatedDTO)
    }

    @Operation(summary = "Delete a customer", description = "Deletes a customer by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Customer deleted successfully"),
            ApiResponse(responseCode = "404", description = "Customer not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('CUSTOMER')")
    fun deleteCustomer(
        @PathVariable
        @Parameter(description = "ID of the customer to delete", example = "1")
        id: Long
    ) : ResponseEntity<Map<String, String>> {
        // Log the deletion of the customer
        logger.info("Deleting customer with ID: $id")

        customerService.deleteCustomer(id)
        return ResponseEntity.ok(mapOf("message" to "Customer deleted successfully"))
    }

    @Operation(
        summary = "Check customer eligibility",
        description = "Verifies whether a user exists and is a customer"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "User is eligible (is a customer)"),
            ApiResponse(responseCode = "400", description = "User exists but is not a customer",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ]),
            ApiResponse(responseCode = "404", description = "User not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @GetMapping("/{userId}/eligibility")
    @PreAuthorize("hasRole('MANAGER') or hasRole('STAFF') or hasRole('CUSTOMER') or hasRole('service_account_reservation')")
    fun checkCustomerEligibility(
        @PathVariable
        @Parameter(description = "ID of the user to check", example = "1")
        userId: Long
    ): ResponseEntity<Boolean> {
        // Log the incoming request for update
        logger.info("Check if customer, with ID: $userId, is eligible")

        val eligibility = customerService.isCustomerEligible(userId)
        return ResponseEntity.ok(eligibility)
    }

    @Operation(
        summary = "Get the profile of the authenticated customer",
        description = "Returns the profile details of the currently authenticated customer"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Profile returned successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = CustomerDTO::class))]
            ),
            ApiResponse(responseCode = "403", description = "Access forbidden",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = it.polito.wa2.g01.usermanagementservice.controllers.ProblemDetail::class)
                    )
                ])
        ]
    )
    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    fun getAuthenticatedCustomerProfile(authentication: Authentication?): ResponseEntity<CustomerDTO> {
        logger.info("[getAuthenticatedCustomerProfile] Fetching profile for authenticated customer")

        val email = (authentication?.principal as? Jwt)?.getClaimAsString("email")
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "Email not found in token") as Throwable

        val customer = customerService.getCustomerByEmail(email)
        logger.info("[getAuthenticatedCustomerProfile] Successfully fetched profile for email={}", email)
        return ResponseEntity.ok(customer)
    }





    @Operation(
        summary = "Rate a customer",
        description = "Allows staff or managers to give a rating to a customer"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Rating submitted successfully"
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid rating value",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = ProblemDetail::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Customer not found",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = ProblemDetail::class))]
            )
        ]
    )
    @PostMapping("/{id}/rating")
    @PreAuthorize("hasRole('service_account_reservation')")
    fun rateCustomer(
        @PathVariable
        @Parameter(description = "ID of the customer to rate", example = "1")
        id: Long,

        //@RequestParam
        @RequestBody
        @Parameter(description = "Rating value (1 to 5)", example = "5")
        rating: RatingRequest
    ): ResponseEntity<Map<String, String>> {
        logger.info("[rateCustomer] Rating customer with ID: $id, rating: $rating")

        if (rating.rating !in 1.00..5.00) {
            logger.warn("Invalid rating value: $rating for customer ID: $id")
            return ResponseEntity.badRequest().body(mapOf("error" to "Rating must be between 1 and 5"))
        }

        customerService.rateCustomer(id, rating.rating)
        return ResponseEntity.ok(mapOf("message" to "Rating submitted successfully"))
    }



}
