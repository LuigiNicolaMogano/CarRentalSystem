package it.polito.wa2.g01.reservationservice.configs

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
class RestClientConfig {

    @Bean
    fun customRestClient(): RestClient {
        val baseUrl = System.getenv("USER_MANAGEMENT_BASE_URL") ?: "http://localhost:8080"
        return RestClient.builder()
            .baseUrl(baseUrl)
            .build()
    }

    @Bean
    fun paymentRestClient(): RestClient {
        val baseUrl = System.getenv("PAYMENT_SERVICE_BASE_URL") ?: "http://localhost:8082"
        return RestClient.builder()
            .baseUrl(baseUrl)
            .build()
    }


    @Bean
    fun analyticsRestClient(): RestClient {
        val baseUrl = System.getenv("ANALYTICS_BASE_URL") ?: "http://analytics-service:8080"
        return RestClient.builder()
            .baseUrl(baseUrl)
            .build()
    }


    @Bean
    fun gpsTrackingRestClient(): RestClient {
        val baseUrl = System.getenv("GPS_TRACKING_BASE_URL") ?: "http://gps-tracking-service:8080"
        return RestClient.builder()
            .baseUrl(baseUrl)
            .build()
    }


}
