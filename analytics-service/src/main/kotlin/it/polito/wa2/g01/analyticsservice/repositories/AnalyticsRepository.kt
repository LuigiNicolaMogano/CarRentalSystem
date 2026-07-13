package it.polito.wa2.g01.analyticsservice.repositories


import it.polito.wa2.g01.analyticsservice.entities.*
import org.springframework.data.jpa.repository.JpaRepository

interface FleetUtilizationRepository : JpaRepository<FleetUtilizationByModelEntity, Long>
interface MaintenanceRankingRepository : JpaRepository<MaintenanceRankingEntity, Long>
interface GpsTripAnalysisRepository : JpaRepository<GpsTripAnalysisEntity, Long>
interface RevenueByVehicleModelRepository : JpaRepository<RevenueByVehicleModelEntity, Long>
interface SeasonalRevenueTrendRepository : JpaRepository<SeasonalRevenueTrendEntity, Long>
