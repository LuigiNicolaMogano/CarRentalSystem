package it.polito.wa2.g01.usermanagementservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@EnableWebSecurity
@Configuration
@EnableMethodSecurity
class SecurityConfig {

    private fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        val converter = JwtAuthenticationConverter()
        converter.setJwtGrantedAuthoritiesConverter(KeycloakRealmRoleConverter())
        return converter
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = listOf("http://localhost:8085")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
        configuration.allowedHeaders = listOf("*")
        configuration.allowCredentials = true
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        return http
            .cors { }
            .authorizeHttpRequests {
                it.requestMatchers("/api/v1/profile/register").permitAll()
                it.requestMatchers("/api/v1/customers/**").hasAnyRole("MANAGER", "STAFF", "CUSTOMER","service_account_reservation")
                it.requestMatchers("/api/v1/staff/**").hasAnyRole("MANAGER", "STAFF")
                it.requestMatchers("/api/v1/fleetmanagers/**").hasAnyRole("MANAGER", "FLEET_MANAGER")
                it.requestMatchers("/api/v1/users/**").hasAnyRole("MANAGER", "STAFF", "CUSTOMER", "FLEET_MANAGER", "service_account_reservation")
                it.requestMatchers("/api/v1/customers/*/eligibility")
                    .hasAnyRole("service_account_reservation", "CUSTOMER", "STAFF", "MANAGER")
                it.requestMatchers("/api/v1/users/*/role")
                    .hasAnyRole("service_account_reservation", "MANAGER", "CUSTOMER")
                it.requestMatchers(
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/swagger-ui.html"
                ).permitAll()
                it.anyRequest().authenticated()
            }
            .oauth2ResourceServer {
                it.jwt { jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()) }
            }
            .sessionManagement { it.sessionCreationPolicy( SessionCreationPolicy.STATELESS) }
            .build()
    }
}
