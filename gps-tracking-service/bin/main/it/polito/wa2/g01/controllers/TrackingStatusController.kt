package it.polito.wa2.g01.controllers

import it.polito.wa2.g01.dtos.TrackingStatusDto
import it.polito.wa2.g01.services.TrackingStatusServiceImpl
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/tracking")
class TrackingStatusController(
    private val trackingStatusService: TrackingStatusServiceImpl
) {

    @PostMapping("/start/{licensePlate}")
    fun startTracking(@PathVariable licensePlate: String): ResponseEntity<TrackingStatusDto> {
        val dto = trackingStatusService.startTracking(licensePlate)
        return ResponseEntity.ok(dto)
    }

    @PostMapping("/stop/{licensePlate}")
    fun stopTracking(@PathVariable licensePlate: String): ResponseEntity<TrackingStatusDto> {
        val dto = trackingStatusService.stopTracking(licensePlate)
        return if (dto != null) ResponseEntity.ok(dto)
        else ResponseEntity.notFound().build()
    }
}