package it.polito.wa2.g01.repositories


import it.polito.wa2.g01.entities.TrackingStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TrackingStatusRepository : JpaRepository<TrackingStatus, String> {
    fun findAllByTrackingTrue(): List<TrackingStatus>
}
