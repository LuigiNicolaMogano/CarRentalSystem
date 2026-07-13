package it.polito.wa2.g01.usermanagementservice.entities

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@DiscriminatorValue("CUSTOMER")
class Customer (

    email: String,
    firstName: String,
    lastName: String,
    phone: String,
    birthDate: LocalDate,

    var preferences: String = "",
    //@Column(nullable = false)
    var eligibility: Boolean ? = null,
    @Column(name = "avg_reliability_score")
    var avgReliabilityScore: Double = 0.0,

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.LAZY) // if we remove an element from the reliabilityScores list, JPA physically deletes it from the DB
    var reliabilityScores: MutableList<UserReliabilityScore> = mutableListOf()

) : User(email, firstName, lastName, phone, birthDate)


