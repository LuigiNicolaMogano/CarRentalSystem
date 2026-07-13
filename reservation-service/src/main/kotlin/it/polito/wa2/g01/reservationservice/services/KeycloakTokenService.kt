package it.polito.wa2.g01.reservationservice.services

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.http.*
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestTemplate

@Service
class KeycloakTokenService(
    @Value("\${keycloak.reservation.token-uri}") private val tokenUri: String,
    @Value("\${keycloak.reservation.client-id}") private val clientId: String,
    @Value("\${keycloak.reservation.client-secret}") private val clientSecret: String,
    restTemplateBuilder: RestTemplateBuilder
) {

    private val restTemplate: RestTemplate = restTemplateBuilder.build()

    fun getAccessToken(): String {
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_FORM_URLENCODED
        }

        val body = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", clientId)
            add("client_secret", clientSecret)
        }

        val request = HttpEntity(body, headers)

        val response = restTemplate.postForEntity(tokenUri, request, Map::class.java)

        return response.body?.get("access_token") as? String
            ?: throw IllegalStateException("Access token not present in response")
    }
}
