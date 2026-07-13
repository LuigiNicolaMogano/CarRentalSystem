package it.polito.wa2.g01.analyticsservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.g01.analyticsservice.dtos.*
import it.polito.wa2.g01.analyticsservice.services.AnalyticsService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics", description = "Analytics and reporting endpoints")
class AnalyticsControllerDb(
    private val analyticsService: AnalyticsService
) {

    @Operation(summary = "Fleet utilization by model")
    @ApiResponse(responseCode = "200", description = "OK",
        content = [Content(schema = Schema(implementation = FleetUtilizationByModelDTO::class))])
    @GetMapping("/fleet/utilization-by-model")
    fun utilizationByModel(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?
    ): List<FleetUtilizationByModelDTO> =
        analyticsService.getFleetUtilizationByModel(startDate, endDate)

    @Operation(summary = "Maintenance ranking by model")
    @ApiResponse(responseCode = "200", description = "OK",
        content = [Content(schema = Schema(implementation = MaintenanceRankingDTO::class))])
    @GetMapping("/fleet/maintenance-ranking")
    fun maintenanceRanking(): List<MaintenanceRankingDTO> =
        analyticsService.getMaintenanceRanking()

    @Operation(summary = "Revenue by vehicle model")
    @ApiResponse(responseCode = "200", description = "OK",
        content = [Content(schema = Schema(implementation = RevenueByVehicleModelDTO::class))])
    @GetMapping("/revenue/by-vehicle-model")
    fun revenueByVehicleModel(): List<RevenueByVehicleModelDTO> =
        analyticsService.getRevenueByVehicleModel()

    @Operation(summary = "Seasonal revenue trends by quarter")
    @ApiResponse(responseCode = "200", description = "OK",
        content = [Content(schema = Schema(implementation = SeasonalRevenueTrendDTO::class))])
    @GetMapping("/revenue/seasonal-trends")
    fun seasonalTrends(@RequestParam year: Int): List<SeasonalRevenueTrendDTO> =
        analyticsService.getSeasonalTrends(year)

    @Operation(summary = "GPS trip analysis in a period")
    @ApiResponse(responseCode = "200", description = "OK",
        content = [Content(schema = Schema(implementation = GpsTripAnalysisDTO::class))])
    @GetMapping("/gps/trip-analysis")
    fun tripAnalysis(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate,
        @RequestParam(required = false) licensePlate: String?
    ): GpsTripAnalysisDTO =
        analyticsService.getGpsTripAnalysis(startDate, endDate, licensePlate)
}
