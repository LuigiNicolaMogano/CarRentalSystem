package it.polito.wa2.g01.analyticsservice.dtos

import java.math.BigDecimal
import java.time.LocalDate
import java.time.Duration
import java.time.LocalDateTime

data class FleetUtilizationByModelDTO(
    val modelName: String,
    val utilizationPercentage: Double,
    val avgKmPerRentalDay: Double,
    val totalActiveRentalDays: Long
)

data class MaintenanceRankingDTO(
    val modelName: String,
    val maintenanceCount: Long,
    val avgMaintenanceInterval: Double,
    val lastMaintenanceDate: LocalDate?
)

data class GpsTripAnalysisDTO(
    val totalTrips: Long,
    val avgTripDuration: Duration,
    val avgTripDistance: Double,
    val totalDistance: Double,
    val longestTrip: Double
)

data class RevenueByVehicleModelDTO(
    val modelName: String,
    val totalRevenue: BigDecimal,
    val avgRevenuePerRental: BigDecimal,
    val rentalCount: Long,
    val revenuePercentage: Double
)

data class SeasonalRevenueTrendDTO(
    val quarter: String,
    val totalRevenue: BigDecimal,
    val growthPercentage: Double,
    val topPerformingModel: String?
)


enum class AnalyticsEventType {
    RESERVATION_CREATED,
    VEHICLE_RETURNED,
    PAYMENT_COMPLETED,
    MISSED_PICKUP,
    VEHICLE_REASSIGNMENT,
    // Add more event types as needed
}

data class AnalyticsEventDTO(
    val eventType: AnalyticsEventType,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val reservationId: Long? = null,
    val customerId: Long? = null,
    val vehicleId: Long? = null,
    val details: Map<String, Any?> = emptyMap()
)

