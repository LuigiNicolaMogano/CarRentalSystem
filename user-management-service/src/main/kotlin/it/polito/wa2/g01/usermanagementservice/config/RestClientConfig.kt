package it.polito.wa2.g01.usermanagementservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
class RestClientConfig {

    @Bean
    fun analyticsRestClient(): RestClient {
        val baseUrl = System.getenv("ANALYTICS_BASE_URL") ?: "http://analytics-service:8080"
        return RestClient.builder()
            .baseUrl(baseUrl)
            .build()
    }


}
