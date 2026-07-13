package it.polito.wa2.g01.analyticsservice.services

import it.polito.wa2.g01.analyticsservice.dtos.*
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDate

interface AnalyticsService {
    fun getFleetUtilizationByModel(startDate: LocalDate?, endDate: LocalDate?): List<FleetUtilizationByModelDTO>
    fun getMaintenanceRanking(): List<MaintenanceRankingDTO>
    fun getGpsTripAnalysis(startDate: LocalDate, endDate: LocalDate, licensePlate: String?): GpsTripAnalysisDTO
    fun getRevenueByVehicleModel(): List<RevenueByVehicleModelDTO>
    fun getSeasonalTrends(year: Int): List<SeasonalRevenueTrendDTO>
}



