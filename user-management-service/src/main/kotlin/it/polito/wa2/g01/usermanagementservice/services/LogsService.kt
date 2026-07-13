package it.polito.wa2.g01.usermanagementservice.services

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpStatusCodeException
import org.springframework.web.client.RestClient
import org.slf4j.LoggerFactory


data class AccessLogDto(
    val timestamp: String,      // Instant ISO-8601
    val userId: String?,        // null se anonimo
    val action: String,
    val ipAddress: String?,
    val status: String,
    val serviceName: String,
    val details: String? = null
)


@Service
class AnalyticsLogSender(
    private val analyticsRestClient: RestClient,
    private val loggingTokenService: LoggingTokenService
) {

    private val logger = LoggerFactory.getLogger(AnalyticsLogSender::class.java)

    fun send(log: AccessLogDto) {
        val token = loggingTokenService.getAccessToken()

        try {
            analyticsRestClient.post()
                .uri("/api/v1/access-logs")
                .header(HttpHeaders.AUTHORIZATION, "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .body(log)
                .retrieve()
                .toBodilessEntity()
        } catch (ex: HttpStatusCodeException) {
            logger.warn(
                "Failed to send log to analytics. status={} body={}",
                ex.statusCode,
                ex.responseBodyAsString
            )
        } catch (ex: Exception) {
            logger.warn("Failed to send log to analytics: {}", ex.message)
        }
    }
}



