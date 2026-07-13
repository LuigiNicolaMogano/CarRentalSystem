package it.polito.wa2.g01.usermanagementservice.staffTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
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
class MockMvcStaffTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `create a new staff user successfully`() {
        val staffDTO = StaffDTO(
            email = "staff@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )

        mockMvc.post("/api/v1/staff/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(staffDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.firstName") { value("John") }
            jsonPath("$.email") { value("staff@example.com") }
            jsonPath("$.position") { value("Developer") }
        }
    }

    @Test
    fun `update an existing staff user successfully`() {
        // Create a new staff first
        val staffDTO = StaffDTO(
            email = "update@example.com",
            phone = "1122334455",
            birthDate = LocalDate.of(1990, 3, 25),
            firstName = "Alice",
            lastName = "Smith",
            position = "Manager",
            hiredDate = LocalDate.of(2018, 11, 1)
        )

        val result = mockMvc.post("/api/v1/staff/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(staffDTO)
        }.andReturn()

        val createdStaff = objectMapper.readTree(result.response.contentAsString)
        val staffId = createdStaff.get("id").asLong()

        // Now update the staff user
        val updatedDTO = staffDTO.copy(
            email = "updated@example.com",
            phone = "9998887777",
            position = "Senior Manager",
            hiredDate = LocalDate.of(2022, 6, 1)
        )

        mockMvc.put("/api/v1/staff/$staffId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.email") { value("updated@example.com") }
            jsonPath("$.phone") { value("9998887777") }
            jsonPath("$.position") { value("Senior Manager") }
        }
    }

    @Test
    fun `delete an existing staff user successfully`() {
        val staffDTO = StaffDTO(
            email = "delete@example.com",
            phone = "2233445566",
            birthDate = LocalDate.of(1987, 4, 15),
            firstName = "Bob",
            lastName = "Johnson",
            position = "HR Specialist",
            hiredDate = LocalDate.of(2021, 7, 1)
        )

        val result = mockMvc.post("/api/v1/staff/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(staffDTO)
        }.andReturn()

        val createdStaff = objectMapper.readTree(result.response.contentAsString)
        val staffId = createdStaff.get("id").asLong()

        // Delete the staff user
        mockMvc.delete("/api/v1/staff/$staffId") {
        }.andExpect {
            status { isOk() }
            jsonPath("$.message") { value("Staff member deleted successfully") }
        }

    }

    @Test
    fun `create staff user with existing email should throw conflict exception`() {
        val staffDTO = StaffDTO(
            email = "conflict@example.com",
            phone = "5551234567",
            birthDate = LocalDate.of(1992, 8, 8),
            firstName = "Clara",
            lastName = "Wilson",
            position = "Team Lead",
            hiredDate = LocalDate.of(2019, 4, 1)
        )

        // Create the first user
        mockMvc.post("/api/v1/staff/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(staffDTO)
        }.andExpect {
            status { isOk() }
        }

        // Attempt to create a second user with the same email should return a conflict
        val exceptionStaffDTO = staffDTO.copy(email = "conflict@example.com")

        mockMvc.post("/api/v1/staff/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(exceptionStaffDTO)
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    fun `update a non-existing staff user should return not found`() {
        val staffId = 999L
        val updatedDTO = StaffDTO(
            email = "nonexistent@example.com",
            phone = "1234567890",
            birthDate = LocalDate.of(1992, 8, 8),
            firstName = "NonExistent",
            lastName = "User",
            position = "Position",
            hiredDate = LocalDate.of(2022, 1, 1)
        )

        mockMvc.put("/api/v1/staff/$staffId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedDTO)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `delete a non-existing staff user should return not found`() {
        val staffId = 999L

        mockMvc.delete("/api/v1/staff/$staffId") {
        }.andExpect {
            status { isNotFound() }
        }
    }
}