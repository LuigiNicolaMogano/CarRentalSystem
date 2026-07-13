package it.polito.wa2.g01.paymentservice.configs

import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestTemplate

@Configuration
class RestClientConfig {

    @Bean
    fun reservationRestClient(): RestTemplate {
        val baseUrl = System.getenv("RESERVATION_SERVICE_BASE_URL") ?: "http://localhost:8081"
        return RestTemplateBuilder()
            .rootUri(baseUrl)
            .build()
    }

}
