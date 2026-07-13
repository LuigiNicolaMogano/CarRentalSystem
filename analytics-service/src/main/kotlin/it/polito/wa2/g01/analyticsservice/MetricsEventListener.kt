package it.polito.wa2.g01.analyticsservice

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.analyticsservice.dtos.AnalyticsEventDTO
import it.polito.wa2.g01.analyticsservice.services.MetricsService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.kafka.annotation.KafkaListener


@Component
class AnalyticsEventListener(
    private val objectMapper: ObjectMapper,
    private val metricsService: MetricsService
) {
    private val logger = LoggerFactory.getLogger(AnalyticsEventListener::class.java)

    @KafkaListener(topics = ["analytics-events"], groupId = "analytics-service")
    fun consume(message: String) {
        try {
            val event = objectMapper.readValue(message, AnalyticsEventDTO::class.java)
            logger.info("Received analytics event: $event")

            // qui puoi discriminare in base al tipo evento
            metricsService.refreshAllMetrics()
        } catch (ex: Exception) {
            logger.error("Error consuming analytics event: ${ex.message}", ex)
        }
    }
}

