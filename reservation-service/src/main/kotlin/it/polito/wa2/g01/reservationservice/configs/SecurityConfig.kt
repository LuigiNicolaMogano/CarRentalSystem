package it.polito.wa2.g01.reservationservice.configs

import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler
import org.springframework.security.web.server.csrf.CsrfToken
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CharacterEncodingFilter
import org.springframework.web.filter.OncePerRequestFilter
import java.io.IOException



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
        configuration.allowedOrigins = listOf(
            "http://localhost:5173",
            "http://localhost:8085"
        )
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
        configuration.allowedHeaders = listOf("*")
        configuration.exposedHeaders = listOf("Content-Type")
        configuration.allowCredentials = true

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }


    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {

        return http
            .cors {}
            .authorizeHttpRequests {
                it.requestMatchers("/api/v1/notifications/stream").permitAll()
                it.requestMatchers("/api/v1/models/**").hasAnyRole("MANAGER", "FLEET_MANAGER", "STAFF", "CUSTOMER")
                it.requestMatchers("/api/v1/vehicles/*/maintenances/**").hasAnyRole("MANAGER", "FLEET_MANAGER", "STAFF")
                it.requestMatchers("/api/v1/vehicles/**").hasAnyRole("MANAGER", "FLEET_MANAGER", "STAFF", "CUSTOMER")
                it.requestMatchers("/api/v1/vehicles/*/notes/**").hasAnyRole("MANAGER", "FLEET_MANAGER", "STAFF")
                it.requestMatchers("/api/v1/reservations/**").hasAnyRole("MANAGER", "FLEET_MANAGER", "STAFF", "CUSTOMER")
                it.requestMatchers("/swagger-ui/", "/v3/api-docs/").permitAll()
                it.anyRequest().authenticated()
            }.csrf {it.disable()}
            .oauth2ResourceServer {
                it.jwt { jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()) }
            }
            .sessionManagement { it.sessionCreationPolicy( SessionCreationPolicy.STATELESS) }
            .build()
    }
}
