package it.polito.wa2.g01.reservationservice.configs

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenAPIConfig {
    @Bean
    fun customOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Reservation Service Application API")
                    .version("1.0")
                    .description("API for handling Reservation Service Application")
            )
    }
}
