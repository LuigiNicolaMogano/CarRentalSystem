package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.CreatePaymentOrderDTO
import it.polito.wa2.g01.reservationservice.dtos.PaymentOrderResponseDTO
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class PaymentOrderService(
    @Qualifier("paymentRestClient") private val paymentRestClient: RestClient,

    private val keycloakTokenService: KeycloakTokenService
    ) {

    private val logger = LoggerFactory.getLogger(PaymentOrderService::class.java)

    fun createPaymentOrder(paymentOrderDTO: CreatePaymentOrderDTO): PaymentOrderResponseDTO? {
        logger.info("[payOrderService] Calling payment service to create a new order")

        try {

            val token = keycloakTokenService.getAccessToken()
            val response = paymentRestClient
                .post()
                .uri("/api/v1/orders/")
                .headers {
                    it.setBearerAuth(token)
                }
                .body(paymentOrderDTO)
                .retrieve()
                .toEntity(PaymentOrderResponseDTO::class.java)
            return response.body
        } catch (ex: Exception) {
            logger.error("[payReservation] Error creating PayPal order", ex)
            return null
        }
    }

}
