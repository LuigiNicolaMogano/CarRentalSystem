package it.polito.wa2.g01.usermanagementservice.controllers
/*
import it.polito.wa2.g01.usermanagementservice.services.KeycloakUserService
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder

@RestController
@RequestMapping("/api/v1/profile")
class UserProfileController(private val keycloakUserService: KeycloakUserService) {

    private val logger = LoggerFactory.getLogger(UserController::class.java)

    // Endpoint per la registrazione dell'utente (Solo Customer)
    @PostMapping("/register")
    fun registerUser(@RequestBody user: UserRequest): ResponseEntity<Any> {
        val roleToAssign = if (user.role.isNullOrBlank()) null else user.role

        return try {
            val userRepresentation = keycloakUserService.registerUser(
                user.username,
                user.email,
                user.password,
                roleToAssign!!
            )
            logger.info("User registered successfully in Keycloak: ${userRepresentation.id}")
            ResponseEntity.ok(userRepresentation)
        } catch (ex: IllegalArgumentException) {
            logger.error("Invalid argument during user registration: ${ex.message}")
            ResponseEntity.badRequest().body(ex.message)
        } catch (ex: Exception) {
            logger.error("Error registering user: ${ex.message}", ex)
            ResponseEntity.status(500).body("Internal server error during user registration")
        }
    }



    // Endpoint per l'aggiornamento del profilo utente (Solo Customer)
    @PutMapping("/update/{userId}")
    fun updateUserProfile(
        @PathVariable userId: String,
        @RequestBody user: UserRequest
    ): ResponseEntity<Any> {
        // Verifica che l'utente autenticato sia lo stesso utente che sta tentando di aggiornare il profilo
        val authenticatedUserId = keycloakUserService.getAuthenticatedUserId()
        if (authenticatedUserId == null || authenticatedUserId != userId) {
            return ResponseEntity.status(401).body("Non sei autorizzato a modificare questo profilo.")
        }

        // Solo il customer può aggiornare il proprio profilo
        val updatedUser = keycloakUserService.updateUser(
            userId, user.email, user.username
        )
        return ResponseEntity.ok(updatedUser)  // Risposta con l'utente aggiornato
    }
}

// Data class per mappare i dati di input per la registrazione e l'aggiornamento
data class UserRequest(val username: String, val email: String, val password: String,val role: String? = null )
*/