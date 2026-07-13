package it.polito.wa2.g01.reservationservice.reservationTest.controller


import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationCreateDTO
import it.polito.wa2.g01.reservationservice.services.UserManagementService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.*
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

import org.springframework.boot.test.mock.mockito.MockBean



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateReservationTest : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @MockBean
    lateinit var userManagementService: UserManagementService

    @Test
    fun `get all reservations without filters`() {
        val response = restTemplate.getForEntity("/api/v1/reservations/", String::class.java)
        assert(response.statusCode == HttpStatus.OK)
        assert(response.hasBody())
        println("Response body: ${response.body}")
    }

    @Test
    fun `get reservation by id - existing`() {
        val id = 1L
        val response = restTemplate.getForEntity("/api/v1/reservations/$id", String::class.java)
        assert(response.statusCode == HttpStatus.OK)
        assert(response.hasBody())
    }

    @Test
    fun `get reservation by id - invalid id`() {
        val id = -1L
        val response = restTemplate.exchange(
            "/api/v1/reservations/$id",
            HttpMethod.GET,
            null,
            ProblemDetail::class.java
        )
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `create a new reservation`() {


        `when`(userManagementService.isCustomerEligible(1L)).thenReturn(true)


        val dto = ReservationCreateDTO(
            customerId = 1L,
            vehicleId = 1L,
            startDate = LocalDateTime.now().plusDays(1),
            endDate = LocalDateTime.now().plusDays(2)
        )

        val response = restTemplate.postForEntity(
            "/api/v1/reservations/",
            dto,
            String::class.java
        )

        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.hasBody())
        println("Created reservation: ${response.body}")
    }

    @Test
    fun `create reservation with past start date`() {
        val dto = ReservationCreateDTO(
            customerId = 1L,
            vehicleId = 1L,
            startDate = LocalDateTime.now().minusDays(1),
            endDate = LocalDateTime.now().plusDays(1)
        )

        val request = HttpEntity(dto, HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        })

        val response = restTemplate.exchange(
            "/api/v1/reservations/",
            HttpMethod.POST,
            request,
            ProblemDetail::class.java
        )

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `pay reservation with valid data`() {
        val reservationId = 1L
        val dto = CreatePaymentOrderDTO(
            reservationId = reservationId,
            customerId = 1L,
            amount = BigDecimal("25.50")
        )

        val request = HttpEntity(dto, HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        })

        val response = restTemplate.exchange(
            "/api/v1/reservations/$reservationId/pay",
            HttpMethod.POST,
            request,
            String::class.java
        )

        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `set reservation as paid with invalid id`() {
        val reservationId = -1L
        val response = restTemplate.exchange(
            "/api/v1/reservations/$reservationId/paid",
            HttpMethod.PUT,
            null,
            ProblemDetail::class.java
        )
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `delete reservation - invalid id`() {
        val reservationId = -42L
        val response = restTemplate.exchange(
            "/api/v1/reservations/$reservationId",
            HttpMethod.DELETE,
            null,
            ProblemDetail::class.java
        )
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }
}
