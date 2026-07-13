package it.polito.wa2.g01.paymentservice.repositories

import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.entities.PaymentOrder
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.math.BigDecimal

@Repository
interface PaymentOrderRepository : JpaRepository<PaymentOrder, Long> {

    fun findByPaypalOrderId(paypalOrderId: String): PaymentOrder?

    @Query("""
        SELECT p FROM PaymentOrder p WHERE
        (:customerId IS NULL OR p.customerId = :customerId) AND
        (:amount IS NULL OR p.amount = :amount) AND
        (:status IS NULL OR p.status = :status) AND
        (:reservationId IS NULL OR p.reservationId = :reservationId)
    """)
    fun findAllWithFilters(
        customerId: Long?,
        amount: BigDecimal?,
        status: OrderStatus?,
        reservationId: Long?,
        pageable: Pageable
    ): Page<PaymentOrder>

}
