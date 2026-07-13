package it.polito.wa2.g01.paymentservice.configs

import com.paypal.sdk.Environment
import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.authentication.ClientCredentialsAuthModel
import org.slf4j.event.Level
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class PaypalClientConfig(
    @Value("\${paypal.client.id}") private val clientId: String,
    @Value("\${paypal.client.secret}") private val clientSecret: String,
    @Value("\${paypal.environment}") private val environment: String,
) {

    @Bean
    fun payPalClient(): PaypalServerSdkClient {

        val paypalEnvironment = when (environment) {
            "sandbox" -> Environment.SANDBOX
            else -> throw IllegalArgumentException("Unknown PayPal environment: $environment")
        }

        return PaypalServerSdkClient.Builder()
            .loggingConfig { builder ->
                builder.level(Level.DEBUG)
                    .requestConfig { logConfigBuilder ->
                        logConfigBuilder.body(true) }
                    .responseConfig { logConfigBuilder -> logConfigBuilder.headers(true) }
            }
            .httpClientConfig { configBuilder ->
                configBuilder.timeout(5000) // 5 seconds timeout
            }
            .clientCredentialsAuth(
                ClientCredentialsAuthModel.Builder(clientId, clientSecret).build()
            )
            .environment(
                paypalEnvironment
            )
            .build()
    }
}
