package it.polito.wa2.g01.reservationservice.noteTest.controller

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateNoteTest : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Test
    fun `get all notes for a vehicle`() {
        val vehicleId = 1
        val response = restTemplate.getForEntity("/api/v1/vehicles/$vehicleId/notes/", String::class.java)
        assert(response.statusCode == HttpStatus.OK)
        assert(response.hasBody())
        println("Response body: ${response.body}")
        assert(response.body?.contains("\"content\"") == true)
    }

    @Test
    fun `get all notes for non-existing vehicle`() {
        val vehicleId = 9999L
        val response = restTemplate.getForEntity("/api/v1/vehicles/$vehicleId/notes/", String::class.java)
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `add new note to a vehicle`() {
        val vehicleId = 1L

        val noteDTO = NoteDTO(
            id = null,
            author = "Test Author",
            content = "Test note for vehicle",
            date = LocalDateTime.now()
        )

        val response = restTemplate.postForEntity(
            "/api/v1/vehicles/$vehicleId/notes/",
            noteDTO,
            NoteDTO::class.java
        )

        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body?.author == "Test Author")
    }

    @Test
    fun `add new note to non-existing vehicle`() {
        val vehicleId = 9999L
        val noteDTO = NoteDTO(
            id = null,
            author = "Test Author",
            content = "Test note for non-existing vehicle",
            date = LocalDateTime.now()
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/notes/",
            HttpMethod.POST,
            HttpEntity(noteDTO, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            ProblemDetail::class.java
        )

        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `add new note with invalid data`() {

        val vehicleId = 1L

        val invalidNoteDTO = NoteDTO(
            id = null,
            author = "", // empty author, invalid
            content = "",   // empty text, invalid
            date = LocalDateTime.now()
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/notes/",
            HttpMethod.POST,
            HttpEntity(invalidNoteDTO, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            ProblemDetail::class.java
        )

        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }
}