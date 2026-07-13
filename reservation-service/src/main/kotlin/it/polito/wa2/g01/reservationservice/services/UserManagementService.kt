package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.controllers.NotACustomerException
import it.polito.wa2.g01.reservationservice.controllers.UserNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.RatingRequest
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.core.ParameterizedTypeReference
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient


@Service
class UserManagementService(
    @Qualifier("customRestClient") private val restClient: RestClient,
    private val keycloakTokenService: KeycloakTokenService
    ) {

    private val logger = LoggerFactory.getLogger(UserManagementService::class.java)

    fun isCustomerEligible(customerId: Long): Boolean {

        logger.info("[isCustomerEligible] Checking eligibility for customerId={}", customerId)
        val url = "/api/v1/customers/{customerId}/eligibility"

        return try {
            val token = keycloakTokenService.getAccessToken()
            logger.info("[isCustomerEligible] Using token: {}", token)
            restClient.get()
                .uri(url, customerId)
                .headers {
                    it.setBearerAuth(token)
                }
                .retrieve()
                .body(Boolean::class.java)
                ?: throw IllegalStateException("Empty response")
        } catch (ex: HttpClientErrorException.NotFound) {
            logger.warn("[isCustomerEligible] CustomerId={} not found", customerId)
            throw UserNotFoundException(customerId)
        } catch (ex: HttpClientErrorException.BadRequest) {
            logger.warn("[isCustomerEligible] CustomerId={} is not a valid customer", customerId)
            throw NotACustomerException(customerId)
        } catch (ex: Exception) {
            logger.error("[isCustomerEligible] Unexpected error while checking eligibility for customerId={}", customerId, ex)
            throw ex
        }
    }

    fun getUserRoleById(userId: Long): String {

        logger.info("[getUserRoleById] Fetching user role for userId={}", userId)
        val url = "/api/v1/users/{userId}/role"

        return try {
            val token = keycloakTokenService.getAccessToken()
            val response = restClient.get()
                .uri(url, userId)
                .headers {
                    it.setBearerAuth(token)
                }
                .retrieve()
                .body(object : ParameterizedTypeReference<Map<String, String>>() {})
                ?: throw IllegalStateException("Empty response")
            logger.info("[getUserRoleById] GET request to URL: $url with userId=$userId")
            response["role"] ?: throw IllegalStateException("Missing 'role' in response")
        } catch (ex: HttpClientErrorException.NotFound) {
            logger.warn("[getUserRoleById] UserId={} not found", userId)
            throw UserNotFoundException(userId)
        } catch (ex: Exception) {
            logger.error("[getUserRoleById] Unexpected error while fetching role for userId={}", userId, ex)
            throw ex
        }
    }


    fun saveCustomerRating(customerId: Long, rating: RatingRequest) {
        logger.info("[saveCustomerRating] Adding new rating=${rating.rating} for customerId=$customerId")

        try {
            val token = keycloakTokenService.getAccessToken()
            val url = "/api/v1/customers/{customerId}/rating"

            val response = restClient.post()
                .uri(url, customerId)
                .headers {
                    it.setBearerAuth(token)
                }
                .body(rating)
                .retrieve()
                .toEntity(String::class.java)
            logger.info("[saveCustomerRating] POST response status for customerId=$customerId: $response")
            logger.info("[saveCustomerRating] Rating successfully added for customerId=$customerId")
        } catch (ex: HttpClientErrorException.NotFound) {
            logger.warn("[saveCustomerRating] CustomerId={} not found", customerId)
            throw UserNotFoundException(customerId)
        } catch (ex: Exception) {
            logger.error("[saveCustomerRating] Failed to add rating for customerId={}", customerId, ex)
            throw ex
        }
    }


}