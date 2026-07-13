package it.polito.wa2.g01.analyticsservice.configs

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
class RestClientConfig {

    @Bean
    fun reservationRestClient(): RestClient {
        val baseUrl = System.getenv("RESERVATION_SERVICE_BASE_URL") ?: "http://localhost:8080/api/v1"
        return RestClient.builder().baseUrl(baseUrl).build()
    }

    @Bean
    fun paymentRestClient(): RestClient {
        val baseUrl = System.getenv("PAYMENT_SERVICE_BASE_URL") ?: "http://localhost:8082/api/v1"
        return RestClient.builder().baseUrl(baseUrl).build()
    }

    @Bean
    fun gpsRestClient(): RestClient {
        val baseUrl = System.getenv("GPS_SERVICE_BASE_URL") ?: "http://localhost:8083/api/v1"
        return RestClient.builder().baseUrl(baseUrl).build()
    }

    @Bean
    fun fleetRestClient(): RestClient {
        val baseUrl = System.getenv("FLEET_SERVICE_BASE_URL") ?: "http://localhost:8084/api/v1"
        return RestClient.builder().baseUrl(baseUrl).build()
    }
}




