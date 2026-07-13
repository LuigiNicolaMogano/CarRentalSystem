package it.polito.wa2.g01.reservationservice.entities

import jakarta.persistence.*
import java.time.LocalDateTime


//Note entity
@Entity
@Table(name = "note")
class Note (
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    //Basic details
    @Column(nullable = false)
    val content: String,
    @Column(nullable = false)
    val author: String,
    @Column(nullable = false)
    val date: LocalDateTime,


    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    val vehicle: Vehicle,
)
