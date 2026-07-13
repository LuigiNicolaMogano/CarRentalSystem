package it.polito.wa2.g01.paymentservice.services

import java.util.*
import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.*
import it.polito.wa2.g01.paymentservice.dtos.PayPalOrderResponseDTO
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Primary
@Transactional
@Validated
class PayPalService(
    @Value("\${paypal.currency}") private val currency: String,
    @Value("\${paypal.return-url}") private val returnUrl: String,
    @Value("\${paypal.cancel-url}") private val cancelUrl: String,
    private val payPalClient: PaypalServerSdkClient
){

    private val logger = LoggerFactory.getLogger(PayPalService::class.java)

    /**
       * Creates a PayPal order
    */
    fun createOrder(totalAmount: String): PayPalOrderResponseDTO? {

        logger.info("[createOrder] Creating PayPal order for amount: $totalAmount $currency")

        val orderRequest = OrderRequest().apply {
            intent = CheckoutPaymentIntent.CAPTURE
        }

        val amount = AmountWithBreakdown().apply {
            currencyCode = currency
            value = String.format(Locale.US, "%.2f", totalAmount.toDouble())
            breakdown = AmountBreakdown().apply {
                itemTotal = Money().apply {
                    currencyCode = currency
                    value = String.format(Locale.US, "%.2f", totalAmount.toDouble())
                }
            }
        }
        val purchaseUnitRequest = PurchaseUnitRequest().apply {
            this.amount = amount
        }
        orderRequest.purchaseUnits = listOf(purchaseUnitRequest)

        val applicationContext = OrderApplicationContext()
        applicationContext.returnUrl = returnUrl
        applicationContext.cancelUrl = cancelUrl

        orderRequest.applicationContext = applicationContext

        val createOrderInput = CreateOrderInput()
        createOrderInput.body = orderRequest

        try {
            val response = payPalClient.ordersController.createOrder(createOrderInput)
            val order = response.result

            val approvalUrl = order.links?.firstOrNull { it.rel == "approve" }?.href

            return if (order.id != null && approvalUrl != null) {
                logger.info("[createOrder] PayPal order created successfully. Order ID: ${order.id}, Status: ${order.status}")
                PayPalOrderResponseDTO(order.id, order.status.toString(), approvalUrl)
            } else {
                logger.warn("[createOrder] PayPal order creation failed: missing order ID or approval URL.")
                null
            }

        } catch (e: Exception) {
            logger.error("Error during PayPal order creation", e)
            return null
        }
    }



    /**
     * Captures payment for an approved order
     */
    fun captureOrder(token: String, payerId: String): Order {

        logger.info("[captureOrder] Capturing PayPal order with token: $token and payerId: $payerId")

        val paymentSource = OrderCaptureRequestPaymentSource ()
        paymentSource.token=Token(token,TokenType.BILLING_AGREEMENT)


        val captureOrderRequest = OrderCaptureRequest()
        captureOrderRequest.paymentSource = paymentSource


        val captureOrderInput = CaptureOrderInput()
        captureOrderInput.body = captureOrderRequest
        captureOrderInput.id = token

        val result = payPalClient.ordersController.captureOrder(captureOrderInput)
        logger.info("[captureOrder] Successfully captured PayPal order with ID: ${result.result.id}")
        return result.result
    }


}
