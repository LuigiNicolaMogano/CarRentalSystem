package it.polito.wa2.g01.paymentservice.dtos


data class PayPalOrderResponseDTO(
    val orderId: String, //Token returned by PayPal, called also paypalOrderId
    val status: String,
    val approvalUrl: String?
)

data class PaymentCompletedEvent(
    val reservationId: Long,
    val paymentStatus: String
)










