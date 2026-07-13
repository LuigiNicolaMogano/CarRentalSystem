package it.polito.wa2.g01.usermanagementservice.fleetManagerTest.controller

import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateFleetManagerTest : IntegrationTest() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `create FleetManager `() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanagers@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )


        val postResponse = restTemplate.postForEntity(
            "/api/v1/fleetmanagers/",
            fleetManagerDTO,
            FleetManagerDTO::class.java
        )
        //println("Status: ${postResponse.statusCode}")
        //println("Response body: ${postResponse.body}")
        assert(postResponse.statusCode == HttpStatus.OK)

        val created = postResponse.body!!
        assert(created.email == "fleetmanagers@example.com")
    }

    @Test
    fun `create a fleetmanager with invalid fields`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "invalid@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(2025, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )
        val response = restTemplate.postForEntity("/api/v1/fleetmanagers/", fleetManagerDTO, ProblemDetail::class.java)
        //println("Status: ${response.statusCode}")
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `create a fleetmanager with duplicate email`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )
        // First creation
        restTemplate.postForEntity(
            "/api/v1/fleetmanagers/",
            fleetManagerDTO,
            FleetManagerDTO::class.java
        )
        // Second creation with same email
        val duplicateResponse = restTemplate.postForEntity("/api/v1/fleetmanagers/",fleetManagerDTO, ProblemDetail::class.java)
        //println("Status: ${postResponse.statusCode}")
        //println("Response body: ${postResponse.body}")
        assert(duplicateResponse.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `update a fleetmanager with non-existent ID`() {
        val fleetManagerID = 999L
        val updatedFleetManagerDTO = FleetManagerDTO(
            email = "fleetmanagers@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )

        val entity = HttpEntity(updatedFleetManagerDTO)
        val response = restTemplate.exchange("/api/v1/fleetmanagers/$fleetManagerID", HttpMethod.PUT, entity, ProblemDetail::class.java)
        //println("Status: ${response.statusCode}")
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `update a fleetmanager`() {
        val fleetManagerID = 3L
        val updatedFleetManagerDTO = FleetManagerDTO(
            email = "update20@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )

        val entity = HttpEntity(updatedFleetManagerDTO)
        val response = restTemplate.exchange("/api/v1/fleetmanagers/$fleetManagerID", HttpMethod.PUT, entity, ProblemDetail::class.java)
        println("Status update: ${response.statusCode}")
        assert(response.statusCode == HttpStatus.OK)
    }

    @Test
    fun `update a fleetmanager with same email`() {
        val fleetManagerID = 3L
        val updatedFleetManagerDTO = FleetManagerDTO(
            email = "oliver@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )

        val entity = HttpEntity(updatedFleetManagerDTO)
        val response = restTemplate.exchange("/api/v1/fleetmanagers/$fleetManagerID", HttpMethod.PUT, entity, ProblemDetail::class.java)
        //println(response.body)
        //println(response.statusCode)
        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `update a fleetmanager with invalid data`() {
        val fleetManagerID = 3L
        val updatedFleetManagerDTO = FleetManagerDTO(
            email = "fleetmanager@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(2026, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )

        val entity = HttpEntity(updatedFleetManagerDTO)
        val response = restTemplate.exchange("/api/v1/fleetmanagers/$fleetManagerID", HttpMethod.PUT, entity, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }


    @Test
    fun `delete fleetmanager - fleetmanager deleted successfully`() {
        val fleetManagerDTO = FleetManagerDTO(
            email = "fleetmanagerdelete@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )


        val postResponse = restTemplate.postForEntity(
            "/api/v1/fleetmanagers/",
            fleetManagerDTO,
            FleetManagerDTO::class.java
        )
        assert(postResponse.statusCode == HttpStatus.OK)

        val idCreated = postResponse.body!!.id
        val response = restTemplate.exchange(
            "/api/v1/fleetmanagers/$idCreated",
            HttpMethod.DELETE,
            null,
            Map::class.java
        )

        println(response.statusCode)
        assert(response.statusCode == HttpStatus.OK)

        val responseBody = response.body
        println(responseBody)
        assert(responseBody?.get("message") == "Fleet Manager deleted successfully")
    }

    @Test
    fun `delete fleet manager- not found`() {
        val fleetManagerID=999L
        val response = restTemplate.exchange(
            "/api/v1/fleetmanagers/${fleetManagerID}", HttpMethod.DELETE, null,
            ProblemDetail::class.java
        )
        //println(response)
        assert(response.statusCode == HttpStatus.NOT_FOUND)
        val problemDetail = response.body!!
        println(problemDetail)
        assert(problemDetail.detail == "User with id $fleetManagerID not found")
    }
}