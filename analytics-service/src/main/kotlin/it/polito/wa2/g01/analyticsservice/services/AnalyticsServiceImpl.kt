package it.polito.wa2.g01.analyticsservice.services

import it.polito.wa2.g01.analyticsservice.dtos.*
import it.polito.wa2.g01.analyticsservice.entities.*
import it.polito.wa2.g01.analyticsservice.repositories.*
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class AnalyticsServiceDbImpl(
    private val fleetRepo: FleetUtilizationRepository,
    private val maintenanceRepo: MaintenanceRankingRepository,
    private val revenueRepo: RevenueByVehicleModelRepository,
    private val seasonalRepo: SeasonalRevenueTrendRepository,
    private val gpsRepo: GpsTripAnalysisRepository
) : AnalyticsService {

    override fun getFleetUtilizationByModel(startDate: LocalDate?, endDate: LocalDate?): List<FleetUtilizationByModelDTO> {
        val windowStart = startDate ?: LocalDate.now().minusDays(90)
        val windowEnd = endDate ?: LocalDate.now()

        return fleetRepo.findAll()
            .filter { it.periodStart <= windowEnd && it.periodEnd >= windowStart }
            .map { FleetUtilizationByModelDTO(
                modelName = it.modelName,
                utilizationPercentage = it.utilizationPercentage,
                avgKmPerRentalDay = it.avgKmPerRentalDay ?: 0.0,
                totalActiveRentalDays = it.totalActiveRentalDays ?: 0
            ) }
            .sortedByDescending { it.utilizationPercentage }
    }

    override fun getMaintenanceRanking(): List<MaintenanceRankingDTO> =
        maintenanceRepo.findAll()
            .map { MaintenanceRankingDTO(
                modelName = it.modelName,
                maintenanceCount = it.maintenanceCount,
                avgMaintenanceInterval = it.avgMaintenanceInterval ?: 0.0,
                lastMaintenanceDate = it.lastMaintenanceDate
            ) }
            .sortedByDescending { it.maintenanceCount }

    override fun getRevenueByVehicleModel(): List<RevenueByVehicleModelDTO> =
        revenueRepo.findAll()
            .map { RevenueByVehicleModelDTO(
                modelName = it.modelName,
                totalRevenue = it.totalRevenue,
                avgRevenuePerRental = it.avgRevenuePerRental ?: it.totalRevenue,
                rentalCount = it.rentalCount,
                revenuePercentage = it.revenuePercentage ?: 0.0
            ) }
            .sortedByDescending { it.totalRevenue }

    override fun getSeasonalTrends(year: Int): List<SeasonalRevenueTrendDTO> =
        seasonalRepo.findAll()
            .filter { it.year == year }
            .sortedBy { it.quarter }
            .map { SeasonalRevenueTrendDTO(
                quarter = it.quarter,
                totalRevenue = it.totalRevenue,
                growthPercentage = it.growthPercentage ?: 0.0,
                topPerformingModel = it.topPerformingModel
            ) }

    override fun getGpsTripAnalysis(startDate: LocalDate, endDate: LocalDate, licensePlate: String?): GpsTripAnalysisDTO {
        val trips = gpsRepo.findAll()
            .filter { it.periodStart <= endDate && it.periodEnd >= startDate }
            .let { list ->
                if (licensePlate != null) list.filter { it.licensePlate == licensePlate } else list
            }

        val totalTrips = trips.sumOf { it.totalTrips }
        val totalDistance = trips.sumOf { it.totalDistance ?: 0.0 }
        val longestTrip = trips.maxOfOrNull { it.longestTrip ?: 0.0 } ?: 0.0
        val avgTripDistance = if (totalTrips > 0) totalDistance / totalTrips else 0.0
        val avgTripDuration = trips.mapNotNull { it.avgTripDuration }.fold(java.time.Duration.ZERO) { acc, d -> acc.plus(d) }
            .dividedBy(if (totalTrips > 0) totalTrips else 1)

        return GpsTripAnalysisDTO(
            totalTrips = totalTrips,
            totalDistance = totalDistance,
            longestTrip = longestTrip,
            avgTripDistance = avgTripDistance,
            avgTripDuration = avgTripDuration
        )
    }
}
