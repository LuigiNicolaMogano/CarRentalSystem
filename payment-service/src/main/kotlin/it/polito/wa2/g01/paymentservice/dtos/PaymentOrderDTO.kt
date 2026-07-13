package it.polito.wa2.g01.paymentservice.dtos


import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.entities.PaymentOrder
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal
import java.time.LocalDateTime


// DTO used for creating a new Payment Order (for the frontend part)
@Validated
data class CreatePaymentOrderDTO(
    @field:NotNull(message = "Reservation ID cannot be null")
    val reservationId: Long,
    @field:NotNull(message = "Customer ID cannot be null")
    val customerId: Long,
    @field:NotNull(message = "Amount cannot be null")
    val amount: BigDecimal,
    val currency: String = "EUR",
    val paypalOrderId: String? = null,
    val approvalPaymentUrl: String? = null,
)

fun CreatePaymentOrderDTO.toEntity(): PaymentOrder {
    return PaymentOrder(
        status = OrderStatus.CREATED,
        amount = this.amount,
        currency = this.currency,
        reservationId = this.reservationId,
        customerId = this.customerId,
        paypalOrderId = this.paypalOrderId,
        approvalPaymentUrl = this.approvalPaymentUrl,
    )
}


// DTO used for reading payment order data (e.g. in responses)
// for GET requests or after a creation to return the Payment Order
@Validated
data class PaymentOrderResponseDTO(
    val id: Long,
    val status: OrderStatus,
    val paypalOrderId: String?,
    val reservationId: Long,
    val customerId: Long,
    val amount: BigDecimal,
    val currency: String,
    val approvalPaymentUrl: String? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
)



fun PaymentOrder.toDTO(): PaymentOrderResponseDTO = PaymentOrderResponseDTO(
        id = this.id,
        status = this.status,
        paypalOrderId = this.paypalOrderId,
        reservationId = this.reservationId,
        customerId = this.customerId,
        amount = this.amount,
        currency = this.currency,
        approvalPaymentUrl = this.approvalPaymentUrl,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
)




