package it.polito.wa2.g01.paymentservice.paymentOrderTest.controller

import it.polito.wa2.g01.paymentservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.paymentservice.dtos.PaymentOrderResponseDTO
import it.polito.wa2.g01.paymentservice.services.PaymentOrderService
import it.polito.wa2.g01.paymentservice.services.PayPalOutboxService
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.paymentservice.IntegrationTest
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
@Transactional
@Rollback
class PaymentOrderControllerTest : IntegrationTest(){

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var paymentOrderService: PaymentOrderService

    @MockBean
    private lateinit var payPalOutboxService: PayPalOutboxService

    private val objectMapper = ObjectMapper()

    @Test
    fun `should create payment order and return 201 status`() {
        // order creation
        val paymentOrderDTO = CreatePaymentOrderDTO(
            reservationId = 1L,
            customerId = 2L,
            amount = BigDecimal("100.00"),
            currency = "USD"
        )

        // server-side mock
        val mockPaymentOrder = PaymentOrderResponseDTO(
            id = 123L,
            reservationId = 1L,
            customerId = 2L,
            amount = BigDecimal("100.00"),
            currency = "USD",
            status = OrderStatus.PENDING,
            paypalOrderId = "5OQ12345EC1234567\n"
        )

        Mockito.`when`(paymentOrderService.createPaymentOrder(paymentOrderDTO)).thenReturn(mockPaymentOrder)

        val response = mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/orders/")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(paymentOrderDTO))
        )
            .andExpect(MockMvcResultMatchers.status().isCreated)
            .andReturn()

        Mockito.verify(paymentOrderService, Mockito.times(1)).createPaymentOrder(paymentOrderDTO)
    }

    @Test
    fun `should capture PayPal order and update status to PAID`() {
        // test param definition
        val token = "paypal-token"
        val payerId = "payer-id"

        // Mock PayPalOutboxService
        Mockito.doNothing().`when`(payPalOutboxService).createPayPalCaptureEvent(token, payerId)
        Mockito.doNothing().`when`(paymentOrderService).changeOrderStatus(token, OrderStatus.PAID)

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/orders/paypal/return")
            .param("token", token)
            .param("PayerID", payerId)
        )
            .andExpect(MockMvcResultMatchers.status().isFound)

        Mockito.verify(payPalOutboxService, Mockito.times(1)).createPayPalCaptureEvent(token, payerId)
        Mockito.verify(paymentOrderService, Mockito.times(1)).changeOrderStatus(token, OrderStatus.PAID)
    }

    @Test
    fun `should cancel PayPal order and update status to CANCELLED`() {
        val token = "paypal-token"

        // Mock PaymentOrderService
        Mockito.doNothing().`when`(paymentOrderService).changeOrderStatus(token, OrderStatus.CANCELLED)

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/orders/paypal/cancel")
            .param("token", token)
        )
            .andExpect(MockMvcResultMatchers.status().isFound)

        // verify that the service method was called with the correct parameters
        Mockito.verify(paymentOrderService, Mockito.times(1)).changeOrderStatus(token, OrderStatus.CANCELLED)
    }

    @Test
    fun `should return a list of payment orders`() {

        val paymentOrderDTO = CreatePaymentOrderDTO(
            reservationId = 1L,
            customerId = 2L,
            amount = BigDecimal("100.00"),
            currency = "USD"
        )

        val paymentOrderDTO2 = CreatePaymentOrderDTO(
            reservationId = 2L,
            customerId = 2L,
            amount = BigDecimal("200.00"),
            currency = "USD"
        )

        // server-side mock
        val paymentOrder1 = PaymentOrderResponseDTO(
            id = 1L,
            reservationId = 1L,
            customerId = 2L,
            amount = BigDecimal("100.00"),
            currency = "USD",
            status = OrderStatus.PENDING,
            paypalOrderId = "5OQ12345EC1234567\n"
        )

        val paymentOrder2 = PaymentOrderResponseDTO(
            id = 2L,
            reservationId = 102L,
            customerId = 2L,
            amount = BigDecimal("200.00"),
            currency = "USD",
            status = OrderStatus.PENDING,
            paypalOrderId = "3MK23456EF8765432\n"
        )


        Mockito.`when`(paymentOrderService.createPaymentOrder(paymentOrderDTO)).thenReturn(paymentOrder1)
        Mockito.`when`(paymentOrderService.createPaymentOrder(paymentOrderDTO2)).thenReturn(paymentOrder2)

        val response = mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/orders/")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(paymentOrderDTO))
        )



        val ordersPage: Page<PaymentOrderResponseDTO> =
            PageImpl(listOf(paymentOrder1, paymentOrder2), PageRequest.of(0, 10), 2)


        Mockito.`when`(paymentOrderService.getAllPaymentOrders(
            customerId = null,
            status = null,
            amount = null,
            reservationId = null,
            pageable = PageRequest.of(0, 10, org.springframework.data.domain.Sort.by("id").ascending())
        )).thenReturn(ordersPage)


        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/orders/")
            .param("page", "0")
            .param("size", "10")
            .accept(MediaType.APPLICATION_JSON)
        )
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()").value(2))  // Verifica che ci siano 2 ordini
            .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].id").value(1))  // Verifica ID del primo ordine
            .andExpect(MockMvcResultMatchers.jsonPath("$.content[1].id").value(2))  // Verifica ID del secondo ordine
    }

    @Test
    fun `should return payment order by id`() {
        val paymentOrderDTO = CreatePaymentOrderDTO(
            reservationId = 1L,
            customerId = 2L,
            amount = BigDecimal("100.00"),
            currency = "USD"
        )

        val paymentOrder = PaymentOrderResponseDTO(
            id = 1L,
            reservationId = 101L,
            customerId = 2L,
            amount = BigDecimal("100.00"),
            currency = "USD",
            status = OrderStatus.PENDING,
            paypalOrderId = "9XT45678AB9876543"
        )

        Mockito.`when`(paymentOrderService.createPaymentOrder(paymentOrderDTO)).thenReturn(paymentOrder)

        val response = mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/orders/")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(paymentOrderDTO))
        )


        Mockito.`when`(paymentOrderService.getPaymentOrderById(1L)).thenReturn(paymentOrder)

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/orders/1"))
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
            .andExpect(MockMvcResultMatchers.jsonPath("$.reservationId").value(101L))
            .andExpect(MockMvcResultMatchers.jsonPath("$.customerId").value(2L))
            .andExpect(MockMvcResultMatchers.jsonPath("$.amount").value(BigDecimal("100.00").toDouble()))
            .andExpect(MockMvcResultMatchers.jsonPath("$.currency").value("USD"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("PENDING"))
    }
}
