package it.polito.wa2.g01.usermanagementservice.config

import org.keycloak.admin.client.Keycloak
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class KeycloakConfig {
    @Bean
    fun keycloak(
        @Value("\${keycloak.auth-server-url}") serverUrl: String,
        @Value("\${keycloak.realm}") realm: String,
        @Value("\${keycloak.resource}") clientId: String,
        @Value("\${keycloak.credentials.secret}") clientSecret: String
    ): Keycloak {
        return Keycloak.getInstance(
            serverUrl,
            realm,
            clientId,
            clientSecret,
            "client_credentials"
        )
    }
}
