package it.polito.wa2.g01.services

import it.polito.wa2.g01.dtos.TrackingStatusDto
import it.polito.wa2.g01.dtos.toDto
import it.polito.wa2.g01.entities.TrackingStatus
import it.polito.wa2.g01.repositories.TrackingStatusRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TrackingStatusServiceImpl(
    private val trackingStatusRepository: TrackingStatusRepository
): TrackingStatusService {

    @Transactional
    override fun startTracking(licensePlate: String): TrackingStatusDto {
        val normalized = licensePlate.trim()
        val entity = TrackingStatus(licensePlate = normalized, tracking = true)
        val saved = trackingStatusRepository.saveAndFlush(entity)
        return saved.toDto()
    }

    @Transactional
    override fun stopTracking(licensePlate: String): TrackingStatusDto? {
        val normalized = licensePlate.trim()
        val existing = trackingStatusRepository.findById(normalized)
        return if (existing.isPresent) {
            val old = existing.get()
            val updated = TrackingStatus(licensePlate = old.licensePlate, tracking = false)
            trackingStatusRepository.saveAndFlush(updated).toDto()
        } else {
            null
        }
    }
}