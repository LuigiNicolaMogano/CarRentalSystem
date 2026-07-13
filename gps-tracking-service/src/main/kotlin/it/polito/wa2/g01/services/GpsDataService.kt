package it.polito.wa2.g01.services

import it.polito.wa2.g01.dtos.GpsDataDto
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.time.Instant
import it.polito.wa2.g01.dtos.GpsStatsDto

@Service
@Validated
interface GpsDataService {
    fun generateGpsData()
    fun getGpsHistory(licensePlate: String): List<GpsDataDto>
    fun getLatest(licensePlate: String): GpsDataDto?
    fun getLatestForActiveCars(): List<GpsDataDto>
    fun getGpsHistoryRange(licensePlate: String, from: Instant, to: Instant): List<GpsDataDto>
    fun getStats(licensePlate: String, from: Instant?, to: Instant?): GpsStatsDto

}