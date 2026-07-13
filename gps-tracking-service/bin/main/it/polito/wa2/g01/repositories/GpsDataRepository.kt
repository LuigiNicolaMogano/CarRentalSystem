package it.polito.wa2.g01.repositories

import it.polito.wa2.g01.entities.GpsData
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface GpsDataRepository : JpaRepository<GpsData, Long> {

    fun findAllByTrackingStatusLicensePlateOrderByTimestampAsc(licensePlate: String): List<GpsData>

    fun findAllByTrackingStatusLicensePlate(licensePlate: String): List<GpsData>

    fun findTopByTrackingStatusLicensePlateOrderByTimestampDesc(licensePlate: String): GpsData?

    fun findAllByTrackingStatusLicensePlateAndTimestampBetweenOrderByTimestampAsc(
        licensePlate: String,
        from: Instant,
        to: Instant
    ): List<GpsData>
}
