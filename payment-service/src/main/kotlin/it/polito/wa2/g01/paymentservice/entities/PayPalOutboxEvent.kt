package it.polito.wa2.g01.paymentservice.entities

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import jakarta.persistence.*
import java.time.Instant



@Entity
@Table(name = "paypal_outbox_events")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class PayPalOutboxEvent(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Column(nullable = false)
    @JsonProperty("paypal_token")
    val paypalToken: String,

    @Column(nullable = false)
    @JsonProperty("payer_id")
    val payerId: String,

    @Column(nullable = false, updatable = false)
    @JsonProperty("created_at")
    val createdAt: Instant = Instant.now(),

    )


