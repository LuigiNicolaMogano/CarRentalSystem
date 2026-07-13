package it.polito.wa2.g01.analyticsservice.entities

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime


@Entity
@Table(name = "fleet_utilization_by_model")
data class FleetUtilizationByModelEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Column(nullable = false)
    val modelName: String,

    @Column(nullable = false)
    val utilizationPercentage: Double,

    val avgKmPerRentalDay: Double? = null,

    val totalActiveRentalDays: Long? = null,

    @Column(nullable = false)
    val periodStart: LocalDate,

    @Column(nullable = false)
    val periodEnd: LocalDate,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "maintenance_ranking")
data class MaintenanceRankingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Column(nullable = false)
    val modelName: String,

    @Column(nullable = false)
    val maintenanceCount: Long,

    val avgMaintenanceInterval: Double? = null,

    val lastMaintenanceDate: LocalDate? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "gps_trip_analysis")
data class GpsTripAnalysisEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    val licensePlate: String? = null,

    @Column(nullable = false)
    val totalTrips: Long,

    @Column(nullable = false)
    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    val avgTripDuration: Duration = Duration.ZERO,

    val avgTripDistance: Double? = null,

    val totalDistance: Double? = null,

    val longestTrip: Double? = null,

    @Column(nullable = false)
    val periodStart: LocalDate,

    @Column(nullable = false)
    val periodEnd: LocalDate,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "revenue_by_vehicle_model")
data class RevenueByVehicleModelEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Column(nullable = false)
    val modelName: String,

    @Column(nullable = false, precision = 15, scale = 2)
    val totalRevenue: java.math.BigDecimal,

    @Column(precision = 15, scale = 2)
    val avgRevenuePerRental: java.math.BigDecimal? = null,

    @Column(nullable = false)
    val rentalCount: Long,

    val revenuePercentage: Double? = null,

    @Column(nullable = false)
    val periodStart: LocalDate,

    @Column(nullable = false)
    val periodEnd: LocalDate,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "seasonal_revenue_trend")
data class SeasonalRevenueTrendEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0L,

    @Column(nullable = false)
    val year: Int,

    @Column(nullable = false, length = 2)
    val quarter: String, // es. "Q1", "Q2"

    @Column(nullable = false, precision = 15, scale = 2)
    val totalRevenue: java.math.BigDecimal,

    val growthPercentage: Double? = null,

    val topPerformingModel: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

