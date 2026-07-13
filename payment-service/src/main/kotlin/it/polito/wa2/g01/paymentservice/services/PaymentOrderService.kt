package it.polito.wa2.g01.paymentservice.services

import it.polito.wa2.g01.paymentservice.dtos.*
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal

@Service
@Validated
interface PaymentOrderService {

    // Create a new payment order for a given reservation ID. Initiates authorization with PayPal
    fun createPaymentOrder(@Valid request: CreatePaymentOrderDTO): PaymentOrderResponseDTO

    // Change the status of an order
    fun changeOrderStatus(paypalID: String, status: OrderStatus)


    // Get order information by ID
    fun getPaymentOrderById(paymentOrderId: Long): PaymentOrderResponseDTO

    // Get all payment orders
    fun getAllPaymentOrders(
        customerId: Long? =null,
        amount: BigDecimal? =null,
        status: OrderStatus?,
        reservationId: Long? =null,
        pageable: Pageable
    ): Page<PaymentOrderResponseDTO>


}