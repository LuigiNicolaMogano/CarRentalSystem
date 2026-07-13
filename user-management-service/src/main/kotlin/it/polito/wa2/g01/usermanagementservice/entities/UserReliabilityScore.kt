package it.polito.wa2.g01.usermanagementservice.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "user_reliability_scores")
class UserReliabilityScore(

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_reliability_scores_seq")
    @SequenceGenerator(name = "user_reliability_scores_seq", sequenceName = "user_reliability_scores_seq", allocationSize = 50)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: Customer,

    @Column(nullable = false)
    var score: Double,

    @Column(nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
)
