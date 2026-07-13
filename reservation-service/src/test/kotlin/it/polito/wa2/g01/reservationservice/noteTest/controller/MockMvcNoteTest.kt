package it.polito.wa2.g01.reservationservice.noteTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class MockMvcNoteTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    val note = NoteDTO(null, "text", "author", LocalDateTime.now())

    @Test
    fun `get all notes for a vehicle`() {
        val vehicleId = 1L

        mockMvc.get("/api/v1/vehicles/$vehicleId/notes/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
        }
    }

    @Test
    fun `create a new note for a vehicle`() {
        val vehicleId = 1L

        mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(note)
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
            jsonPath("$.author") { value("author") }
            jsonPath("$.content") { value("text") }
        }
    }

    @Test
    fun `create a note for non-existing vehicle`() {
        val vehicleId = 999L

        mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(note)
        }.andExpect {
            status { isNotFound() }
        }
    }
}