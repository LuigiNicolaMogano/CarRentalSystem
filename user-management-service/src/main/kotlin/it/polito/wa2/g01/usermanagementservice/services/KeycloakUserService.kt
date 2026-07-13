package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.controllers.UserController
import it.polito.wa2.g01.usermanagementservice.dtos.toCustomerDTO
import it.polito.wa2.g01.usermanagementservice.entities.Customer
import org.keycloak.admin.client.Keycloak
import org.keycloak.admin.client.resource.UserResource
import org.keycloak.admin.client.resource.UsersResource
import org.keycloak.representations.idm.CredentialRepresentation
import org.keycloak.representations.idm.UserRepresentation
import it.polito.wa2.g01.usermanagementservice.services.CustomerServiceImpl
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import java.time.LocalDate
import org.slf4j.LoggerFactory

/*
@Service
class KeycloakUserService (private val keycloak: Keycloak, private val customerService: CustomerServiceImpl) {

    private val logger = LoggerFactory.getLogger(UserController::class.java)


    @Value("\${keycloak.realm}")
    lateinit var realm: String

    fun registerUser(username: String, email: String, password: String, role: String): UserRepresentation {
        logger.info("Starting user registration for username: {} with role: {}", username, role)

        if (role != "CUSTOMER") {
            logger.error("Attempt to register user with invalid role: {}", role)
            throw IllegalArgumentException("Only a 'CUSTOMER' can register.")
        }

        val user = UserRepresentation().apply {
            this.username = username
            this.email = email
            this.firstName = "Default FirstName" // Puoi passare altri dati dal frontend
            this.lastName = "Default LastName"   // Puoi passare altri dati dal frontend
            this.credentials = listOf(
                mapOf("type" to "password", "value" to password, "temporary" to false)
            ) as List<CredentialRepresentation?>?
            this.realmRoles = listOf(role)  // Assegna il ruolo durante la registrazione
        }

        val usersResource: UsersResource = keycloak.realm(realm).users()
        val response = usersResource.create(user)
        logger.info("Keycloak user creation HTTP response status: {}", response.status)

        if (response.status == 201) {
            val createdUser = response.location?.let {
                val userId = it.path.split("/").last()
                logger.info("User created with ID: {}", userId)
                keycloak.realm(realm).users().get(userId).toRepresentation()
            } ?: run {
                logger.error("Could not retrieve created user representation")
                throw Exception("Error retrieving created user")
            }

            val customerCreatedDTO = Customer(
                firstName = createdUser.firstName ?: "Default FirstName",
                lastName = createdUser.lastName ?: "Default LastName",
                email = createdUser.email ?: email,
                phone = "Default Phone",
                birthDate = LocalDate.of(2000, 1, 1),
                preferences = "",
                eligibility = null,
                reliabilityScore = 3.0
            ).toCustomerDTO()

            try {
                logger.info("Creating customer in local service: {}", customerCreatedDTO)
                customerService.createCustomer(customerCreatedDTO)
                logger.info("Customer successfully created in local service")
            } catch (ex: Exception) {
                logger.error("Exception while creating customer in local service: {}", ex.message, ex)
                throw ex
            }

            return createdUser
        } else {
            logger.error("Failed to create user in Keycloak. HTTP status: {}", response.status)
            throw Exception("Error creating user")
        }
    }

    // Funzione per aggiornare i dati di un utente esistente
    fun updateUser(userId: String, newEmail: String, newUsername: String): UserRepresentation {
        // Verifica che il ruolo dell'utente non cambi
        val userResource: UserResource = keycloak.realm(realm).users().get(userId)
        val updatedUser = userResource.toRepresentation()

        // Non permettiamo il cambio del ruolo, mantenendo sempre 'CUSTOMER'
        updatedUser.email = newEmail
        updatedUser.username = newUsername

        // Aggiorna solo email e username, senza toccare il ruolo
        userResource.update(updatedUser)
        return updatedUser
    }

    // Funzione per ottenere l'ID dell'utente autenticato
    fun getAuthenticatedUserId(): String? {
        val authentication: Authentication = SecurityContextHolder.getContext().authentication
        return authentication.name // Restituisce l'ID dell'utente autenticato
    }
}
*/