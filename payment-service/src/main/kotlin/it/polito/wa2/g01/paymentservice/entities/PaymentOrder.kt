package it.polito.wa2.g01.paymentservice.entities

import jakarta.persistence.*
import java.time.LocalDateTime
import java.math.BigDecimal

enum class OrderStatus {
    CREATED,
    PENDING,
    CANCELLED,
    PAID,
    COMPLETED
}


@Entity
@Table(name = "payment_orders")
data class PaymentOrder(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Enumerated(EnumType.STRING)
    var status: OrderStatus = OrderStatus.CREATED,

    @Column(nullable = false)
    var amount: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var currency: String = "EUR",

    @Column(nullable = false)
    var reservationId: Long,

    @Column(nullable = false)
    var customerId: Long,

    var paypalOrderId: String? = null,

    var approvalPaymentUrl: String? = null,

    @Column(nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column
    var updatedAt: LocalDateTime? = null,
) {

    @PreUpdate
    fun onUpdate() {
        this.updatedAt = LocalDateTime.now()
    }

}

