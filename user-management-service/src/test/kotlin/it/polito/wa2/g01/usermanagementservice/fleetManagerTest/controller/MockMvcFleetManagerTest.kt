package it.polito.wa2.g01.usermanagementservice.fleetManagerTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class MockMvcFleetManagerTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `create a new fleet manager successfully`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager@example.com",
            firstName = "John",
            lastName = "Doe",
            phone = "1234567890",
            birthDate = LocalDate.of(1985, 7, 10)
        )

        mockMvc.post("/api/v1/fleetmanagers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(fleetManagerDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.firstName") { value("John") }
            jsonPath("$.email") { value("fleetmanager@example.com") }
        }
    }

    @Test
    fun `create fleet manager with existing email should return conflict`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager@example.com",
            firstName = "John",
            lastName = "Doe",
            phone = "1234567890",
            birthDate = LocalDate.of(1985, 7, 10)
        )

        // First creation
        mockMvc.post("/api/v1/fleetmanagers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(fleetManagerDTO)
        }.andExpect {
            status { isOk() }
        }

        // Attempt to create a fleet manager with the same email
        mockMvc.post("/api/v1/fleetmanagers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(fleetManagerDTO)
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    fun `update an existing fleet manager successfully`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager@example.com",
            firstName = "John",
            lastName = "Doe",
            phone = "1234567890",
            birthDate = LocalDate.of(1985, 7, 10)
        )

        val result = mockMvc.post("/api/v1/fleetmanagers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(fleetManagerDTO)
        }.andReturn()

        val createdFleetManager = objectMapper.readTree(result.response.contentAsString)
        val fleetManagerId = createdFleetManager.get("id").asLong()

        // Update the fleet manager
        val updatedDTO = fleetManagerDTO.copy(
            email = "updated@example.com",
            firstName = "UpdatedFirstName",
            lastName = "UpdatedLastName"
        )

        mockMvc.put("/api/v1/fleetmanagers/$fleetManagerId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.email") { value("updated@example.com") }
            jsonPath("$.firstName") { value("UpdatedFirstName") }
        }
    }

    @Test
    fun `update a non-existing fleet manager should return not found`() {
        val fleetManagerId = 999L
        val updatedDTO = FleetManagerDTO(
            email = "nonexistent@example.com",
            firstName = "NonExistent",
            lastName = "User",
            phone = "1234567890",
            birthDate = LocalDate.of(1990, 1, 1)
        )

        mockMvc.put("/api/v1/fleetmanagers/$fleetManagerId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedDTO)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `delete an existing fleet manager successfully`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager@example.com",
            firstName = "John",
            lastName = "Doe",
            phone = "1234567890",
            birthDate = LocalDate.of(1985, 7, 10)
        )

        val result = mockMvc.post("/api/v1/fleetmanagers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(fleetManagerDTO)
        }.andReturn()

        val createdFleetManager = objectMapper.readTree(result.response.contentAsString)
        val fleetManagerId = createdFleetManager.get("id").asLong()

        // Delete the fleet manager
        mockMvc.delete("/api/v1/fleetmanagers/$fleetManagerId") {
        }.andExpect {
            status { isOk() }
            jsonPath("$.message") { value("Fleet Manager deleted successfully") }
        }
    }

    @Test
    fun `delete a non-existing fleet manager should return not found`() {
        val fleetManagerId = 999L

        mockMvc.delete("/api/v1/fleetmanagers/$fleetManagerId") {
        }.andExpect {
            status { isNotFound() }
        }
    }
}