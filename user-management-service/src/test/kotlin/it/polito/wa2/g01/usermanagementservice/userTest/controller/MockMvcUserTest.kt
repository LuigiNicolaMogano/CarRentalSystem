package it.polito.wa2.g01.usermanagementservice.userTest.controller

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
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class MockMvcUserTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `get all users successfully with pagination and sorting`() {
        mockMvc.get("/api/v1/users/") {
            param("page", "0")
            param("size", "10")
            param("sort", "id,asc")
        }.andExpect {
            status { isOk() }
            jsonPath("$.content.size()") { value(10) }
            jsonPath("$.content[0].id") { exists() }
        }
    }


    @Test
    fun `get user by ID successfully`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager2@example.com",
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


        mockMvc.get("/api/v1/users/${fleetManagerId}") {
        }.andExpect {
            status { isOk() }
            jsonPath("$.id") { value(fleetManagerId) }
            jsonPath("$.email") { value("fleetmanager2@example.com") }
            jsonPath("$.firstName") { value("John") }
        }
    }

    @Test
    fun `get user by non-existing ID should return not found`() {
        val userId = 999L
        mockMvc.get("/api/v1/users/${userId}") {
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.detail") { value("User with id $userId not found") }
        }
    }


    @Test
    fun `get user role by ID successfully`() {
        mockMvc.get("/api/v1/users/1/role") {
        }.andExpect {
            status { isOk() }
            jsonPath("$.role") { value("CUSTOMER") }
        }
    }


    @Test
    fun `get user role by non-existing ID should return not found`() {
        val userId = 999L
        mockMvc.get("/api/v1/users/${userId}/role") {
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.detail") { value("User with id $userId not found") }
        }
    }

    @Test
    fun `get all users with invalid page size should return bad request`() {
        mockMvc.get("/api/v1/users/") {
            param("page", "-1")
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get all users with invalid size should return bad request`() {
        mockMvc.get("/api/v1/users/") {
            param("size", "0")  // invalid dimension
        }.andExpect {
            status { isBadRequest() }
        }
    }


    @Test
    fun `get user by invalid ID should return bad request`() {
        mockMvc.get("/api/v1/users/0") {  // invalid ID
        }.andExpect {
            status { isBadRequest() }
        }
    }
}