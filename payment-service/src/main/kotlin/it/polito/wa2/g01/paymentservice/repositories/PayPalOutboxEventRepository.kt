package it.polito.wa2.g01.paymentservice.repositories

import it.polito.wa2.g01.paymentservice.entities.PayPalOutboxEvent
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PayPalOutboxEventRepository : JpaRepository<PayPalOutboxEvent, Long> {
}