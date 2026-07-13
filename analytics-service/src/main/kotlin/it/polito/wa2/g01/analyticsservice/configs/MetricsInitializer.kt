package it.polito.wa2.g01.analyticsservice.configs

import it.polito.wa2.g01.analyticsservice.services.MetricsService
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class MetricsInitializer(
    private val metricsService: MetricsService
) {
    @EventListener(ApplicationReadyEvent::class)
    fun initMetrics() {
        metricsService.refreshAllMetrics()
    }
}
