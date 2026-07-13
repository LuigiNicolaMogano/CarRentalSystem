package it.polito.wa2.g01.paymentservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI


@RestControllerAdvice
class PaymentOrderAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(PaymentOrderNotFoundException::class)
    fun handlePaymentOrderNotFound(ex: PaymentOrderNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Payment order not found"
            detail = ex.message
            type = URI("https://example.org/payment-order-not-found-error")
        }
    }

    @ExceptionHandler(PayPalOrderErrorException::class)
    fun handlePayPalOrderErrorException(ex: PayPalOrderErrorException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Error in PayPal order creation"
            detail = ex.message
            type = URI("https://example.org/paypal-order-error")
        }
    }
}


class PaymentOrderNotFoundException(paymentOrderId: Long) :
    RuntimeException("Payment order with ID $paymentOrderId not found")

class PayPalOrderErrorException() :
    RuntimeException("Impossible to create PayPal order")





