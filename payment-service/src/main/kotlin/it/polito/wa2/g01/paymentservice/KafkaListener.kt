package it.polito.wa2.g01.paymentservice

import it.polito.wa2.g01.paymentservice.entities.PayPalOutboxEvent
import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.paymentservice.dtos.PaymentCompletedEvent
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import it.polito.wa2.g01.paymentservice.entities.OrderStatus
import it.polito.wa2.g01.paymentservice.repositories.PaymentOrderRepository
import it.polito.wa2.g01.paymentservice.services.PayPalService
import it.polito.wa2.g01.paymentservice.services.PaymentOrderService
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import java.time.Duration



@Component
class PaymentOrderListener(
    private val objectMapper: ObjectMapper,
    private val paymentOrderRepository: PaymentOrderRepository,
    private val paypalService: PayPalService,
    private val paymentOrderService: PaymentOrderService,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    private val logger = LoggerFactory.getLogger(PaymentOrderListener::class.java)

    @KafkaListener(
        topics = ["paypal.public.paypal_outbox_events"],
        groupId = "paypal-kafka"
    )
    @Transactional
    fun processCaptureRequest(
        message: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment
    ) {
        if (message.isEmpty()) {
            logger.info("[PaymentOrderListener] Message queue is empty")
            ack.acknowledge()
            return
        }

        try {
            val event = objectMapper.readValue(message, PayPalOutboxEvent::class.java)
            val paypalToken = event.paypalToken
            val payerId = event.payerId

            val order = paymentOrderRepository.findByPaypalOrderId(paypalToken)
                ?: run {
                    logger.info("[PaymentOrderListener] Payment order not found, paypalId: $paypalToken")
                    ack.acknowledge()
                    return
                }

            when (order.status) {

                OrderStatus.COMPLETED -> {
                    logger.info("[PaymentOrderListener] Order with ID ${order.id} is already completed")
                    ack.acknowledge()
                    return
                }

                OrderStatus.PAID -> {
                    // Attempt capture flow
                    val paypalOrder = paypalService.captureOrder(paypalToken, payerId)

                    val isOrderCompleted = paypalOrder.status == com.paypal.sdk.models.OrderStatus.COMPLETED
                    val isCaptureCompleted = paypalOrder.purchaseUnits
                        .firstOrNull()
                        ?.payments
                        ?.captures
                        ?.firstOrNull()
                        ?.status?.toString() == "COMPLETED"

                    logger.info(
                        "[PaymentOrderListener] PayPal capture verification — orderCompleted: $isOrderCompleted, captureCompleted: $isCaptureCompleted"
                    )

                    if (isOrderCompleted && isCaptureCompleted) {
                        // Update the payment order
                        logger.info("[PaymentOrderListener] Changing order from status ${order.status} to COMPLETED")
                        paymentOrderService.changeOrderStatus(paypalToken, OrderStatus.COMPLETED)

                        // Create an event to send to ReservationService via Kafka
                        logger.info("[PaymentOrderListener] Creating payment completed event to Kafka for ReservationService")
                        val paymentCompletedEvent = PaymentCompletedEvent(
                            reservationId = order.reservationId,
                            paymentStatus = "COMPLETED"
                        )
                        // Send the event to Kafka
                        logger.info("[PaymentOrderListener] Sending payment completed event to Kafka")
                        val eventPayload = objectMapper.writeValueAsString(paymentCompletedEvent)
                        kafkaTemplate.send("reservation.payment.completed", eventPayload)

                        logger.info("[PaymentOrderListener] PayPal payment captured successfully for order with ID ${order.id}")
                    } else {
                        logger.info("[PaymentOrderListener] PayPal capture failed for order with ID ${order.id}")
                    }

                    ack.acknowledge()
                }

                else -> {
                    logger.info("[PaymentOrderListener] Ignoring PayPal outbox event with token: $paypalToken")
                }
            }


        } catch (ex: Exception) {
            logger.info("[PaymentOrderListener] Error processing PayPal outbox event: ${ex.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}
