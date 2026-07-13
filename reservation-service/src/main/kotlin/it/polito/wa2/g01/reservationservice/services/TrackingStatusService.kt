package it.polito.wa2.g01.reservationservice.services

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpStatusCode
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpStatusCodeException
import org.springframework.web.client.RestClient

@Service
class TrackingStatusClient(
    @Qualifier("gpsTrackingRestClient") private val gpsTrackingRestClient: RestClient,
    private val keycloakTokenService: KeycloakTokenService
) {

    private val logger = LoggerFactory.getLogger(TrackingStatusClient::class.java)

    fun startTracking(licensePlate: String) {
        val token = keycloakTokenService.getAccessToken()
        try {
            gpsTrackingRestClient
                .post()
                .uri("/api/v1/tracking/start/{licensePlate}", licensePlate)
                .headers { it.setBearerAuth(token) }
                .retrieve()
                .toBodilessEntity()
        } catch (ex: HttpStatusCodeException) {
            logger.warn(
                "[startTracking] Failed to start tracking for plate={} status={} body={}",
                licensePlate,
                ex.statusCode,
                ex.responseBodyAsString
            )
        } catch (ex: Exception) {
            logger.warn("[startTracking] Failed to start tracking for plate={}: {}", licensePlate, ex.message)
        }
    }

    fun stopTracking(licensePlate: String) {
        val token = keycloakTokenService.getAccessToken()
        try {
            gpsTrackingRestClient
                .post()
                .uri("/api/v1/tracking/stop/{licensePlate}", licensePlate)
                .headers { it.setBearerAuth(token) }
                .retrieve()
                .toBodilessEntity()
        } catch (ex: HttpStatusCodeException) {
            if (ex.statusCode == HttpStatusCode.valueOf(404)) {
                logger.info("[stopTracking] Tracking already absent for plate={} (404)", licensePlate)
                return
            }
            logger.warn(
                "[stopTracking] Failed to stop tracking for plate={} status={} body={}",
                licensePlate,
                ex.statusCode,
                ex.responseBodyAsString
            )
        } catch (ex: Exception) {
            logger.warn("[stopTracking] Failed to stop tracking for plate={}: {}", licensePlate, ex.message)
        }
    }
}
