package it.polito.wa2.g01.services
import it.polito.wa2.g01.dtos.TrackingStatusDto
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
@Service
@Validated
interface TrackingStatusService {
    fun startTracking(licensePlate: String): TrackingStatusDto
    fun stopTracking(licensePlate: String): TrackingStatusDto?

}