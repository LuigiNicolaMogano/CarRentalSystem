package it.polito.wa2.g01.usermanagementservice.controllers

import it.polito.wa2.g01.usermanagementservice.services.UserService
import org.springframework.data.domain.Page
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import it.polito.wa2.g01.usermanagementservice.dtos.UserDTO
import org.springframework.web.bind.annotation.*
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.usermanagementservice.dtos.UserNotificationEvent
import it.polito.wa2.g01.usermanagementservice.services.NotificationServiceImpl
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize

@RestController
@Tag(name="Users", description = "Endpoints for managing users")
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
    private val notificationServiceImpl: NotificationServiceImpl
) {

    private val logger = LoggerFactory.getLogger(UserController::class.java)

    @Operation(
        summary = "Get all users",
        description = "Returns a list of all users"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = [Content(mediaType = "application/json", schema = Schema(implementation = UserDTO::class))])
        ])
    @GetMapping("/")
    @PreAuthorize("hasRole('MANAGER')")
    fun getAllUsers(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String
    ): Page<UserDTO> {
        logger.info("[getAllUsers] Fetching users with params: page={}, size={}, sort={}", page, size, sort)
        if(page < 0) {
            logger.warn("[getAllUsers] Invalid page value: {}", page)
            throw IllegalArgumentException("Page index must be non-negative")
        }
        if(size <= 0) {
            logger.warn("[getAllUsers] Invalid size value: {}", size)
            throw IllegalArgumentException("Page size must be greater than zero")
        }

        val users = userService.getAllUsers(page, size, sort)
        logger.info("[getAllUsers] Successfully fetched {} users", users.totalElements)
        return users
    }

    @Operation(
        summary = "Get user by ID",
        description = "Returns user details for a given user ID"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "User found",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = UserDTO::class))]
            ),
            ApiResponse(responseCode = "404", description = "User not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @GetMapping("/{userId}")
    //@PreAuthorize("hasRole('MANAGER')")
    fun getUserById(@PathVariable userId: Long): UserDTO {
        logger.info("[getUserById] Fetching user with ID={}", userId)
        if(userId <= 0) {
            logger.warn("[getUserById] Invalid user ID: {}", userId)
            throw IllegalArgumentException("User ID must be positive")
        }
        val user = userService.getUserById(userId)
        logger.info("[getUserById] Successfully retrieved user with ID={}", userId)
        return user
    }

    @Operation(
        summary = "Get the role of a user by ID",
        description = "Returns user's role for a given user ID"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Role returned correctly",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = UserDTO::class))]
            ),
            ApiResponse(responseCode = "404", description = "User not found",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ProblemDetail::class)
                    )
                ])
        ]
    )
    @GetMapping("/{userId}/role")
    @PreAuthorize("hasRole('MANAGER') or hasRole('CUSTOMER') or hasRole('service_account_reservation')")
    fun getUserRoleById(@PathVariable userId: Long): ResponseEntity<Map<String, String>> {
        logger.info("[getUserRoleById] Fetching role for user ID={}", userId)

        if(userId <= 0) {
            logger.warn("[getUserRoleById] Invalid user ID: {}", userId)
            throw IllegalArgumentException("User ID must be positive")
        }

        val role = userService.getUserRoleById(userId)
        logger.info("[getUserRoleById] Successfully fetched role='{}' for user ID={}", role, userId)
        return ResponseEntity.ok(mapOf("role" to role))
    }

    @Operation(
        summary = "Get all notifications for a user",
        description = "Returns a list of notifications for a given user ID"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = [Content(mediaType = "application/json", schema = Schema(implementation = UserNotificationEvent::class))])
    ])
    @GetMapping("/notifications/{userId}")
    fun getUserNotifications(@PathVariable userId: Long): List<UserNotificationEvent> {
        return notificationServiceImpl.getNotificationsByUserId(userId)
    }

}
