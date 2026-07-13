package it.polito.wa2.g01.paymentservice.paymentOrderTest.service

import it.polito.wa2.g01.paymentservice.IntegrationTest
import it.polito.wa2.g01.paymentservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.repositories.PaymentOrderRepository
import it.polito.wa2.g01.paymentservice.services.PaymentOrderService

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class PaymentOrderServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var paymentOrderService: PaymentOrderService

    @Autowired
    private lateinit var paymentOrderRepository: PaymentOrderRepository

    @BeforeEach
    fun setup() {
        paymentOrderRepository.deleteAll()
    }

    @Test
    @Transactional
    @Rollback
    fun `test create payment order`() {
        val paymentOrder = CreatePaymentOrderDTO(
            amount = BigDecimal.valueOf(100.0),
            currency = "EUR",
            reservationId = 1L,
            customerId = 1L,
        )

        val savedPaymentOrder = paymentOrderService.createPaymentOrder(paymentOrder)

        Assertions.assertNotNull(savedPaymentOrder.id)
        Assertions.assertEquals(paymentOrder.amount, savedPaymentOrder.amount)
        Assertions.assertEquals(paymentOrder.currency, savedPaymentOrder.currency)
    }


    @Test
    @Transactional
    @Rollback
    fun `test get payment order by ID - success`() {
        val paymentOrder = CreatePaymentOrderDTO(
            amount = BigDecimal.valueOf(50.0),
            currency = "EUR",
            reservationId = 2L,
            customerId = 2L,
        )
        val saved = paymentOrderService.createPaymentOrder(paymentOrder)

        val retrieved = paymentOrderService.getPaymentOrderById(saved.id)
        Assertions.assertEquals(saved.id, retrieved.id)
    }

    @Test
    @Transactional
    @Rollback
    fun `test get payment order by ID - not found`() {
        val paymentOrderId = 9999L
        val exception = Assertions.assertThrows(Exception::class.java) {
            paymentOrderService.getPaymentOrderById(paymentOrderId)
        }
        Assertions.assertTrue(exception.message!!.contains("Payment order with ID $paymentOrderId not found"))
    }

    @Test
    @Transactional
    @Rollback
    fun `test change payment order status`() {
        val paymentOrder = CreatePaymentOrderDTO(
            amount = BigDecimal.valueOf(120.0),
            currency = "EUR",
            reservationId = 3L,
            customerId = 3L,
        )
        val saved = paymentOrderService.createPaymentOrder(paymentOrder)

        paymentOrderService.changeOrderStatus(saved.paypalOrderId!!, OrderStatus.COMPLETED)
        val updated = paymentOrderRepository.findByPaypalOrderId(saved.paypalOrderId!!)
        Assertions.assertEquals(OrderStatus.COMPLETED, updated?.status)
    }

    @Test
    @Transactional
    @Rollback
    fun `test change payment order status - not found`() {
        val exception = Assertions.assertThrows(IllegalStateException::class.java) {
            paymentOrderService.changeOrderStatus("nonexistent", OrderStatus.CANCELLED)
        }
        Assertions.assertEquals("Order not found", exception.message)
    }


    @Test
    @Transactional
    @Rollback
    fun `test get all payment orders with filters`() {
        val dto = CreatePaymentOrderDTO(
            amount = BigDecimal.valueOf(200.0),
            currency = "EUR",
            reservationId = 10L,
            customerId = 100L,
        )
        paymentOrderService.createPaymentOrder(dto)

       val result = paymentOrderService.getAllPaymentOrders(
            customerId = 100L,
            amount = BigDecimal.valueOf(200.0),
            status = OrderStatus.PENDING,
            reservationId = 10L,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(100L, result.content.first().customerId)
    }


}

