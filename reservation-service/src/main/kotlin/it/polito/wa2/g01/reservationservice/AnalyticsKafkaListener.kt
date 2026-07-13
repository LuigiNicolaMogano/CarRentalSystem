package it.polito.wa2.g01.reservationservice

import it.polito.wa2.g01.reservationservice.dtos.AnalyticsEventDTO
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service


@Service
class AnalyticsEventProducer(
    private val kafkaTemplate: KafkaTemplate<String, AnalyticsEventDTO>,
) {
    private val logger = LoggerFactory.getLogger(AnalyticsEventProducer::class.java)

    fun sendAnalyticsEvent(event: AnalyticsEventDTO) {
        kafkaTemplate.send("analytics-events", event)
        logger.info("Sent analytics event: $event")
    }
}
