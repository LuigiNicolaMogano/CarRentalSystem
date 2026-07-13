package it.polito.wa2.g01.usermanagementservice.services

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.http.*
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestTemplate

@Service
class LoggingTokenService(
    @Value("\${keycloak.logging.token-uri}") private val tokenUri: String,
    @Value("\${keycloak.logging.client-id}") private val clientId: String,
    @Value("\${keycloak.logging.client-secret}") private val clientSecret: String,
    restTemplateBuilder: RestTemplateBuilder
) {
    private val restTemplate: RestTemplate = restTemplateBuilder.build()

    fun getAccessToken(): String = fetch(tokenUri, clientId, clientSecret)

    private fun fetch(tokenUri: String, clientId: String, clientSecret: String): String {
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_FORM_URLENCODED }
        val body = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", clientId)
            add("client_secret", clientSecret)
        }
        val response = restTemplate.postForEntity(tokenUri, HttpEntity(body, headers), Map::class.java)
        return response.body?.get("access_token") as? String
            ?: throw IllegalStateException("Access token not present in response")
    }
}
