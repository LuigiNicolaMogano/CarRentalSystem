package it.polito.wa2.g01.paymentservice.paymentOrderTest.service


import io.mockk.*
import it.polito.wa2.g01.paymentservice.controllers.PayPalOrderErrorException
import it.polito.wa2.g01.paymentservice.controllers.PaymentOrderNotFoundException
import it.polito.wa2.g01.paymentservice.dtos.*
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.entities.PaymentOrder
import it.polito.wa2.g01.paymentservice.repositories.PaymentOrderRepository
import it.polito.wa2.g01.paymentservice.services.PayPalService
import it.polito.wa2.g01.paymentservice.services.PaymentOrderServiceImpl
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.*
import org.springframework.data.domain.*
import java.math.BigDecimal
import java.util.*

class PaymentOrderServiceImplTest {

    private lateinit var paymentOrderRepository: PaymentOrderRepository
    private lateinit var paypalService: PayPalService
    private lateinit var service: PaymentOrderServiceImpl

    private lateinit var paymentOrder: PaymentOrder
    private lateinit var dto: CreatePaymentOrderDTO

    @BeforeEach
    fun setUp() {
        paymentOrderRepository = mockk()
        paypalService = mockk()
        service = PaymentOrderServiceImpl(paymentOrderRepository, paypalService)

        paymentOrder = PaymentOrder(
            id = 1L,
            reservationId = 10L,
            customerId = 20L,
            amount = BigDecimal("100.00"),
            currency = "USD",
            status = OrderStatus.CREATED,
            paypalOrderId = null,
            approvalPaymentUrl = null,
        )

        dto = CreatePaymentOrderDTO(
            reservationId = 10L,
            customerId = 20L,
            amount = BigDecimal("100.00"),
            currency = "USD",
            paypalOrderId = null,
        )
    }

    /*****************************
     * CREATE PAYMENT ORDER
     ******************************/
    @Test
    fun `createPaymentOrder returns PaymentOrderResponseDTO when PayPal order is created`() {
        val paypalResponse = PayPalOrderResponseDTO(
            orderId = "paypal123",
            status = "CREATED",
            approvalUrl = "https://paypal.com/approve"
        )

        every { paypalService.createOrder("100.00") } returns paypalResponse
        every { paymentOrderRepository.save(any()) } returns paymentOrder.copy(
            id = 1L,
            paypalOrderId = paypalResponse.orderId,
            approvalPaymentUrl = paypalResponse.approvalUrl,
            status = OrderStatus.PENDING
        )

        val result = service.createPaymentOrder(dto)

        assertNotNull(result)
        assertEquals("paypal123", result.paypalOrderId)
        assertEquals(OrderStatus.PENDING, result.status)
    }

    @Test
    fun `createPaymentOrder throws exception when PayPal order creation fails`() {
        every { paypalService.createOrder(any()) } returns null

        assertThrows(PayPalOrderErrorException::class.java) {
            service.createPaymentOrder(dto)
        }
    }

    /*****************************
     * GET PAYMENT ORDER BY ID
     ******************************/
    @Test
    fun `getPaymentOrderById returns PaymentOrderResponseDTO if found`() {
        every { paymentOrderRepository.findById(1L) } returns Optional.of(paymentOrder)

        val result = service.getPaymentOrderById(1L)

        assertEquals(1L, result.id)
        assertEquals(10L, result.reservationId)
    }

    @Test
    fun `getPaymentOrderById throws exception if not found`() {
        every { paymentOrderRepository.findById(1L) } returns Optional.empty()

        assertThrows(PaymentOrderNotFoundException::class.java) {
            service.getPaymentOrderById(1L)
        }
    }
    /*****************************
     * CHANGE ORDER STATUS
     ******************************/
    @Test
    fun `changeOrderStatus updates status correctly`() {
        every { paymentOrderRepository.findByPaypalOrderId("paypal123") } returns paymentOrder
        every { paymentOrderRepository.save(any()) } returns paymentOrder

        service.changeOrderStatus("paypal123", OrderStatus.COMPLETED)

        assertEquals(OrderStatus.COMPLETED, paymentOrder.status)
    }

    @Test
    fun `changeOrderStatus throws when order not found`() {
        every { paymentOrderRepository.findByPaypalOrderId("invalid") } returns null

        assertThrows(IllegalStateException::class.java) {
            service.changeOrderStatus("invalid", OrderStatus.COMPLETED)
        }
    }


    /*****************************
     * GET ALL PAYMENT ORDERS
     ******************************/
    @Test
    fun `getAllPaymentOrders returns paged DTO list`() {
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(listOf(paymentOrder))

        every {
            paymentOrderRepository.findAllWithFilters(
                customerId = 20L,
                amount = BigDecimal("100.00"),
                status = OrderStatus.CREATED,
                reservationId = 10L,
                pageable = pageable
            )
        } returns page

        val result = service.getAllPaymentOrders(20L, BigDecimal("100.00"), OrderStatus.CREATED, 10L, pageable)

        assertEquals(1, result.totalElements)
        assertEquals(10L, result.content.first().reservationId)
    }
}