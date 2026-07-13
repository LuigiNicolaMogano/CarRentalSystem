package it.polito.wa2.g01.reservationservice.maintenanceTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.MaintenanceDTO
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class MockMvcMaintenanceTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `get list of maintenances`() {
        val id = 1L
        mockMvc.get("/api/v1/vehicles/$id/maintenances/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
        }
    }

    @Test
    fun `invalid request - date range is invalid`() {
        val id = 1L

        mockMvc.get("/api/v1/vehicles/$id/maintenances/") {
            param("startDate", "2025-04-10")
            param("endDate", "2025-04-01")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    fun `invalid request - negative page`() {
        val id = 1L
        mockMvc.get("/api/v1/vehicles/$id/maintenances/?page=-1") {
            accept = MediaType.APPLICATION_JSON
        }
            .andExpect {
                status { is4xxClientError() }
            }
    }

    @Test
    fun `invalid request - size zero`() {
        val id = 1L
        mockMvc.get("/api/v1/vehicles/$id/maintenances/?size=0") {
            accept = MediaType.APPLICATION_JSON
        }
            .andExpect {
                status { is4xxClientError() }
            }
    }

    @Test
    fun `get maintenance by id - maintenance found`() {
        val vehicleId = 1L
        val maintenanceId = 1L
        mockMvc.get("/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
        }
    }

    @Test
    fun `get maintenance by id - maintenance not found`() {
        val vehicleId = 1L
        val maintenanceId = 999L
        mockMvc.get("/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `get maintenance by id - vehicle not found`() {
        val vehicleId = 999L
        val maintenanceId = 1L
        mockMvc.get("/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `add maintenance - valid request`() {
        val maintenance = MaintenanceDTO(
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.parse("2025-05-05"),
            endDate = LocalDate.parse("2025-05-10"),
            description = "Description of a test.",
            vehicleId = 1L,
        )

        mockMvc.post("/api/v1/vehicles/${maintenance.vehicleId}/maintenances/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenance)
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    fun `add maintenance - invalid data range`() {
        val maintenance = MaintenanceDTO(
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.parse("2025-05-10"),
            endDate = LocalDate.parse("2025-05-05"),
            description = "Description of a test.",
            vehicleId = 1L,
        )

        mockMvc.post("/api/v1/vehicles/${maintenance.vehicleId}/maintenances/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenance)
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    fun `update maintenance - valid request`() {
        val maintenanceId = 1L
        val maintenanceUpdate = MaintenanceDTO(
            status = MaintenanceStatus.IN_PROGRESS, //change
            startDate = LocalDate.parse("2025-05-05"),
            endDate = LocalDate.parse("2025-05-10"),
            description = "Description of a test - update.", //change
            vehicleId = 1L,
        )

        mockMvc.put("/api/v1/vehicles/${maintenanceUpdate.vehicleId}/maintenances/$maintenanceId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenanceUpdate)
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    fun `update maintenance - vehicle not found`() {
        val maintenanceId = 1L

        val maintenanceUpdate = MaintenanceDTO(
            status = MaintenanceStatus.IN_PROGRESS, //change
            startDate = LocalDate.parse("2025-05-05"),
            endDate = LocalDate.parse("2025-05-10"),
            description = "Description of a test - update.", //change
            vehicleId = 888L, //non exist
        )

        mockMvc.put("/api/v1/vehicles/${maintenanceUpdate.vehicleId}/maintenances/$maintenanceId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenanceUpdate)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `update maintenance - maintenance not found`() {
        val maintenanceId = 888L

        val maintenanceUpdate = MaintenanceDTO(
            status = MaintenanceStatus.IN_PROGRESS, //change
            startDate = LocalDate.parse("2025-05-05"),
            endDate = LocalDate.parse("2025-05-10"),
            description = "Description of a test - update.", //change
            vehicleId = 1L,
        )

        mockMvc.put("/api/v1/vehicles/${maintenanceUpdate.vehicleId}/maintenances/$maintenanceId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenanceUpdate)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `update vehicle - invalid data range`() {
        val maintenanceId = 1L

        val maintenanceUpdate = MaintenanceDTO(
            status = MaintenanceStatus.IN_PROGRESS, //change
            startDate = LocalDate.parse("2025-05-10"), //incorrect change
            endDate = LocalDate.parse("2025-05-05"), //incorrect change
            description = "Description of a test - update.", //change
            vehicleId = 1L,
        )

        mockMvc.put("/api/v1/vehicles/${maintenanceUpdate.vehicleId}/maintenances/$maintenanceId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenanceUpdate)
        }.andExpect {
            status { is4xxClientError() }
        }
    }
}