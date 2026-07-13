package it.polito.wa2.g01.controllers

import it.polito.wa2.g01.dtos.GpsDataDto
import it.polito.wa2.g01.services.GpsDataServiceImpl
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Instant
import it.polito.wa2.g01.dtos.GpsStatsDto

@RestController
@RequestMapping("/api/v1/gps")
class GpsQueryController(
    private val gpsDataService: GpsDataServiceImpl
) {

    private val logger = LoggerFactory.getLogger(GpsQueryController::class.java)

    @GetMapping("/print")
    fun printToConsole(): String {
        println(" Questa stringa è stata stampata sulla console del server.")
        return "Stringa stampata con successo!"
    }

    @GetMapping("/{licensePlate}")
    fun getGpsHistory(@PathVariable licensePlate: String): ResponseEntity<List<GpsDataDto>> {
        logger.info("[getGpsHistory] Retrieved GPS history for licensePlate={}", licensePlate)
        val data = gpsDataService.getGpsHistory(licensePlate)
        logger.info("[getGpsHistory] Retrieved GPS history for licensePlate={}", licensePlate)
        logger.info("[getGpsHistory] GPS history: {} ", data)
        return ResponseEntity.ok(data)
    }

    @GetMapping("/{licensePlate}/latest")
    fun getLatest(@PathVariable licensePlate: String): ResponseEntity<GpsDataDto> {
        logger.info("[getLatest] licensePlate={}", licensePlate)
        val latest = gpsDataService.getLatest(licensePlate)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(latest)
    }

    @GetMapping("/latest")
    fun getLatestForActiveCars(): ResponseEntity<List<GpsDataDto>> {
        logger.info("[getLatestForActiveCars] request")
        val latestList = gpsDataService.getLatestForActiveCars()
        return ResponseEntity.ok(latestList)
    }

    @GetMapping("/{licensePlate}/range")
    fun getGpsHistoryRange(
        @PathVariable licensePlate: String,
        @RequestParam from: String,
        @RequestParam to: String
    ): ResponseEntity<List<GpsDataDto>> {
        val fromI = Instant.parse(from)
        val toI = Instant.parse(to)
        val data = gpsDataService.getGpsHistoryRange(licensePlate, fromI, toI)
        return ResponseEntity.ok(data)
    }

    @GetMapping("/{licensePlate}/stats")
    fun getStats(
        @PathVariable licensePlate: String,
        @RequestParam(required = false) from: String?,
        @RequestParam(required = false) to: String?
    ): ResponseEntity<GpsStatsDto> {
        val fromI = from?.let { Instant.parse(it) }
        val toI = to?.let { Instant.parse(it) }
        return ResponseEntity.ok(gpsDataService.getStats(licensePlate, fromI, toI))
    }
}