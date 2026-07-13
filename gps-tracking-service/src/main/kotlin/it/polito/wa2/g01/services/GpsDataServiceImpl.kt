package it.polito.wa2.g01.services

import it.polito.wa2.g01.dtos.GpsDataDto
import it.polito.wa2.g01.dtos.toDTO
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import it.polito.wa2.g01.repositories.*
import it.polito.wa2.g01.entities.GpsData
import org.springframework.context.annotation.Primary
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.slf4j.LoggerFactory
import it.polito.wa2.g01.dtos.GpsStatsDto
import java.time.Instant
import kotlin.math.*

@Service
@Primary
@Transactional
@Validated
class GpsDataServiceImpl(
    private val gpsDataRepository: GpsDataRepository,
    private val trackingStatusRepository: TrackingStatusRepository
): GpsDataService {

    private val logger = LoggerFactory.getLogger(this.javaClass)

    @Scheduled(fixedRate = 10_000)
    override fun generateGpsData() {
        val activeCars = trackingStatusRepository.findAllByTrackingTrue()
        logger.debug("[generateGpsData] Active cars with tracking=true: {}", activeCars.size)
        for (entry in activeCars) {
            // recupera ultimo punto (se esiste)
            val lastGps = try {
                gpsDataRepository
                    .findTopByTrackingStatusLicensePlateOrderByTimestampDesc(entry.licensePlate)
            } catch (ex: Exception) {
                logger.warn(
                    "[generateGpsData] Failed to fetch last GPS point for plate={}: {}",
                    entry.licensePlate,
                    ex.message
                )
                continue
            }

            if (lastGps == null) {
                logger.debug("[generateGpsData] plate={} no previous GPS points; generating initial point", entry.licensePlate)
            } else {
                logger.debug(
                    "[generateGpsData] plate={} lastPoint ts={} lat={} lon={}",
                    entry.licensePlate,
                    lastGps.timestamp,
                    lastGps.latitude,
                    lastGps.longitude
                )
            }
            val (baseLat, baseLon) = if (lastGps == null) {
                // primo punto: random iniziale
                Pair(
                    45.0 + Math.random(),
                    9.0 + Math.random()
                )
            } else {
                Pair(lastGps.latitude, lastGps.longitude)
            }
            // spostamento 400m
            val distanceKm = 0.4
            val angle = Math.random() * 2 * Math.PI

            val deltaLat = (distanceKm / 111.0) * Math.cos(angle)
            val deltaLon = (distanceKm / (111.0 * Math.cos(Math.toRadians(baseLat)))) * Math.sin(angle)

            val newLat = baseLat + deltaLat
            val newLon = baseLon + deltaLon

            val gps = GpsData(
                trackingStatus = entry,
                timestamp = Instant.now(),
                latitude = newLat,
                longitude = newLon
            )
            gpsDataRepository.save(gps)
            logger.info("[TRACKING] $gps")
        }
    }


    override fun getGpsHistory(licensePlate: String): List<GpsDataDto> {
        return gpsDataRepository.findAllByTrackingStatusLicensePlate(licensePlate).map { it.toDTO()}
    }


    override fun getLatest(licensePlate: String): GpsDataDto? {
        return gpsDataRepository
            .findTopByTrackingStatusLicensePlateOrderByTimestampDesc(licensePlate)
            ?.toDTO()
    }

    override fun getLatestForActiveCars(): List<GpsDataDto> {
        val activeCars = trackingStatusRepository.findAllByTrackingTrue()

        // N query (una per auto): ok per progetto/demo, poi si ottimizza se serve
        return activeCars.mapNotNull { car ->
            gpsDataRepository
                .findTopByTrackingStatusLicensePlateOrderByTimestampDesc(car.licensePlate)
                ?.toDTO()
        }
    }



    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }

    override fun getGpsHistoryRange(licensePlate: String, from: Instant, to: Instant): List<GpsDataDto> {
        return gpsDataRepository
            .findAllByTrackingStatusLicensePlateAndTimestampBetweenOrderByTimestampAsc(licensePlate, from, to)
            .map { it.toDTO() }
    }

    override fun getStats(licensePlate: String, from: Instant?, to: Instant?): GpsStatsDto {
        val points = when {
            from != null && to != null ->
                gpsDataRepository.findAllByTrackingStatusLicensePlateAndTimestampBetweenOrderByTimestampAsc(licensePlate, from, to)
            else ->
                gpsDataRepository.findAllByTrackingStatusLicensePlateOrderByTimestampAsc(licensePlate)
        }.map { it.toDTO() }

        if (points.isEmpty()) return GpsStatsDto(licensePlate, 0, 0.0, null, null)

        var dist = 0.0
        for (i in 1 until points.size) {
            dist += haversineKm(
                points[i - 1].latitude, points[i - 1].longitude,
                points[i].latitude, points[i].longitude
            )
        }

        val firstTs = points.first().timestamp
        val lastTs = points.last().timestamp

        return GpsStatsDto(
            licensePlate = licensePlate,
            points = points.size,
            distanceKm = dist,
            from = firstTs,
            to = lastTs
        )
    }
}
