package it.polito.wa2.g01.paymentservice.paymentOrderTest.controller

import it.polito.wa2.g01.paymentservice.IntegrationTest
import it.polito.wa2.g01.paymentservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.paymentservice.dtos.PaymentOrderResponseDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.*
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplatePaymentOrderTest : IntegrationTest() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `create a valid payment order`() {
        val dto = CreatePaymentOrderDTO(1L, 2L, BigDecimal("50.00"), "USD")
        val response = restTemplate.postForEntity(
            "/api/v1/orders/",
            dto,
            PaymentOrderResponseDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body)
        assertEquals(dto.reservationId, response.body!!.reservationId)
    }

    @Test
    fun `create payment order with invalid data should return 400`() {
        val dto = CreatePaymentOrderDTO(-1L, 2L, BigDecimal("-10.00"), "")
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val request = HttpEntity(dto, headers)

        val response = restTemplate.exchange(
            "/api/v1/orders/",
            HttpMethod.POST,
            request,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `paypal return missing params should return 400`() {
        val response = restTemplate.getForEntity("/api/v1/orders/paypal/return", String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `paypal cancel missing token should return 400`() {
        val response = restTemplate.getForEntity("/api/v1/orders/paypal/cancel", String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

}
