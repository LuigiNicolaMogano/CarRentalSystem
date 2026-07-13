package it.polito.wa2.g01.reservationservice.dtos

import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal
import java.time.LocalDateTime


data class PayPalOrderResponseDTO(
    val orderId: String,
    val status: String,
    val approvalUrl: String?
)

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

@Validated
data class PaymentOrderResponseDTO(
    val id: Long,
    val status: String,
    val paypalOrderId: String?,
    val reservationId: Long,
    val customerId: Long,
    val amount: BigDecimal,
    val currency: String,
    val approvalPaymentUrl: String? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
)



enum class OrderStatus {
    CREATED,
    PENDING,
    CANCELLED,
    PAID,
    COMPLETED
}


data class PaymentCompletedEvent(
    val reservationId: Long,
    val paymentStatus: String
)





