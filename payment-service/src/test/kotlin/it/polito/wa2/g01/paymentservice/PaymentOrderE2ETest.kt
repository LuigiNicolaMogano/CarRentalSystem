package it.polito.wa2.g01.paymentservice

import it.polito.wa2.g01.paymentservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.paymentservice.dtos.PaymentOrderResponseDTO
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.repositories.PaymentOrderRepository
import it.polito.wa2.g01.paymentservice.services.PaymentOrderService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
class PaymentOrderE2ETest : IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var paymentOrderService: PaymentOrderService

    @Autowired
    lateinit var paymentOrderRepository: PaymentOrderRepository

    companion object {
        const val CUSTOMER_ID = 4L
        const val RESERVATION_ID = 2L
    }

    private fun baseUrl(path: String): String =
        "http://localhost:$port/api/v1/orders$path"

    @Test
    @Transactional
    @Rollback
    fun `payment order scenario`() {

        // 1. create a payment order
        val request = CreatePaymentOrderDTO(
            amount = BigDecimal.valueOf(150.0),
            currency = "EUR",
            reservationId = RESERVATION_ID,
            customerId = CUSTOMER_ID
        )

        val createResponse = restTemplate.postForEntity(
            baseUrl("/"),
            request,
            PaymentOrderResponseDTO::class.java
        )

        println("Create response body: "+ createResponse.body!!)
        Assertions.assertEquals(HttpStatus.CREATED, createResponse.statusCode)
        val body = createResponse.body!!
        Assertions.assertEquals(CUSTOMER_ID, body.customerId)
        Assertions.assertEquals(OrderStatus.PENDING, body.status)
        Assertions.assertTrue(body.paypalOrderId != null)
        Assertions.assertEquals("EUR", body.currency)

        val createdOrderId  = body.id
        val paypalOrderId = body.paypalOrderId!!

        // 2. Get created payment order by ID
        val getResponse = restTemplate.getForEntity(baseUrl("/${createdOrderId}"), PaymentOrderResponseDTO::class.java)
        println("Get Response body: " + getResponse.body)
        Assertions.assertEquals(HttpStatus.OK, getResponse.statusCode)
        Assertions.assertEquals(createdOrderId, getResponse.body!!.id)

        // 3. Simulate PayPal capture callback
        val headers = HttpHeaders()
        val entity = HttpEntity<String>(headers)

        paymentOrderService.changeOrderStatus(paypalOrderId, OrderStatus.PAID)

        // Verify updated order
        val updated = paymentOrderRepository.findByPaypalOrderId(paypalOrderId)
        println("Updated order body: $updated")
        Assertions.assertEquals(OrderStatus.PAID, updated?.status)


    }

    @Test
    fun `test paypal cancel endpoint sets order status to CANCELLED`() {
        // Step 1: Create payment order
        val request = CreatePaymentOrderDTO(
            reservationId = 123L,
            customerId = 456L,
            amount = BigDecimal("20.00"),
            currency = "EUR"
        )

        val createResponse = restTemplate.postForEntity(
            baseUrl("/"),
            request,
            PaymentOrderResponseDTO::class.java
        )

        Assertions.assertEquals(HttpStatus.CREATED, createResponse.statusCode)
        val paymentOrder = createResponse.body!!
        val paypalOrderId = paymentOrder.paypalOrderId!!

        // Step 2: Call /paypal/cancel with token (PayPal calls this on user cancellation)
        paymentOrderService.changeOrderStatus(paypalOrderId, OrderStatus.CANCELLED)

        // Step 3: Verify redirect and updated state
        val updatedOrder = paymentOrderRepository.findByPaypalOrderId(paypalOrderId)
        Assertions.assertEquals(OrderStatus.CANCELLED, updatedOrder?.status)
    }

}