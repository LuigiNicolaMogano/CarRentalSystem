package it.polito.wa2.g01.analyticsservice.entities

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "access_logs")
class AccessLog(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val timestamp: Instant,

    @Column(name = "user_id")
    val userId: String? = null,

    @Column(name = "action", nullable = false)
    val action: String,

    @Column(name = "ip_address")
    val ipAddress: String?,

    @Column(nullable = false)
    val status: String,

    @Column(name = "service_name", nullable = false)
    val serviceName: String,

    @Column(columnDefinition = "TEXT")
    val details: String?
)