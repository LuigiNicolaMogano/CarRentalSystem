package it.polito.wa2.g01.paymentservice.services


import it.polito.wa2.g01.paymentservice.entities.PayPalOutboxEvent
import it.polito.wa2.g01.paymentservice.repositories.PayPalOutboxEventRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PayPalOutboxService(private val outboxRepository: PayPalOutboxEventRepository) {

    @Transactional
    fun createPayPalCaptureEvent(paypalToken: String, payerId: String) {
        val event = PayPalOutboxEvent(
            paypalToken = paypalToken,
            payerId = payerId,
        )
        outboxRepository.save(event)
    }

}