package it.polito.wa2.g01.analyticsservice.services

import it.polito.wa2.g01.analyticsservice.dtos.*
import it.polito.wa2.g01.analyticsservice.entities.*
import it.polito.wa2.g01.analyticsservice.repositories.*
import org.slf4j.LoggerFactory
import org.springframework.core.ParameterizedTypeReference
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max
import org.springframework.web.client.RestClient

@Service
class MetricsService(
    private val fleetRepo: FleetUtilizationRepository,
    private val maintenanceRepo: MaintenanceRankingRepository,
    private val revenueRepo: RevenueByVehicleModelRepository,
    private val seasonalRepo: SeasonalRevenueTrendRepository,
    private val gpsRepo: GpsTripAnalysisRepository,
    private val reservationRestClient: RestClient,
    private val paymentRestClient: RestClient,
    private val keycloakTokenService: KeycloakTokenService
) {

    private val logger = LoggerFactory.getLogger(MetricsService::class.java)

    fun refreshAllMetrics() {
        logger.info("Refreshing all metrics...")
        calculateFleetUtilization()
        calculateMaintenanceRanking()
        calculateRevenueByVehicleModel()
        calculateSeasonalTrends()
        calculateGpsTripAnalysis()
        logger.info("Metrics refresh completed.")
    }

    private fun calculateFleetUtilization() {
        logger.info("Calculating fleet utilization...")
        val vehicles = fetchVehicles()
        val reservations = fetchReservations()
        val perModel = mutableMapOf<String, MutableList<Long>>()

        vehicles.forEach { v ->
            val vehicleReservations = reservations.filter { it.vehicle.id == v.id }
            val totalDays = vehicleReservations.sumOf {
                val start = it.startDate.toLocalDate()
                val end = it.endDate.toLocalDate()
                max(0, ChronoUnit.DAYS.between(start, end))
            }
            perModel.computeIfAbsent(v.model.model) { mutableListOf() }.add(totalDays)
        }

        fleetRepo.deleteAll()
        perModel.forEach { (modelName, daysList) ->
            val entity = FleetUtilizationByModelEntity(
                modelName = modelName,
                utilizationPercentage = daysList.sum().toDouble() / 90 * 100,
                totalActiveRentalDays = daysList.sum().toLong(),
                avgKmPerRentalDay = 0.0,
                periodStart = LocalDate.now().minusDays(90),
                periodEnd = LocalDate.now()
            )
            fleetRepo.save(entity)
            logger.debug("Saved fleet utilization: $entity")
        }
        logger.info("Fleet utilization calculation completed.")
    }

    private fun calculateMaintenanceRanking() {
        logger.info("Calculating maintenance ranking...")
        val vehicles = fetchVehicles()
        val perModel = mutableMapOf<String, MutableList<Pair<Long, LocalDate?>>>()

        vehicles.forEach { v ->
            val maintenances = fetchMaintenancesForVehicle(v.id!!)
            val count = maintenances.size.toLong()
            val lastDate = maintenances.mapNotNull { it.endDate }.maxOrNull()
            perModel.computeIfAbsent(v.model.model) { mutableListOf() }.add(count to lastDate)
        }

        maintenanceRepo.deleteAll()
        perModel.forEach { (modelName, values) ->
            val totalCount = values.sumOf { it.first }
            val lastDate = values.mapNotNull { it.second }.maxOrNull()
            val avgInterval = if (totalCount > 1) 180.0 else 0.0
            val entity = MaintenanceRankingEntity(
                modelName = modelName,
                maintenanceCount = totalCount,
                avgMaintenanceInterval = avgInterval,
                lastMaintenanceDate = lastDate
            )
            maintenanceRepo.save(entity)
            logger.debug("Saved maintenance ranking: $entity")
        }
        logger.info("Maintenance ranking calculation completed.")
    }

    private fun calculateRevenueByVehicleModel() {
        logger.info("Calculating revenue by vehicle model...")
        val vehicles = fetchVehicles().associateBy { it.id!! }
        val orders = fetchAllPaymentOrders()
        val revenueByModel = mutableMapOf<String, MutableList<BigDecimal>>()

        orders.forEach { o ->
            val reservation = safeFetchReservation(o.reservationId)
            val modelName = reservation?.vehicle?.model?.model ?: return@forEach
            revenueByModel.computeIfAbsent(modelName) { mutableListOf() }.add(o.amount)
        }

        revenueRepo.deleteAll()
        revenueByModel.forEach { (modelName, amounts) ->
            val sum = amounts.fold(BigDecimal.ZERO) { acc, a -> acc + a }
            val avg = if (amounts.isNotEmpty()) sum.divide(BigDecimal.valueOf(amounts.size.toLong()), 2, BigDecimal.ROUND_HALF_UP) else BigDecimal.ZERO
            val entity = RevenueByVehicleModelEntity(
                modelName = modelName,
                totalRevenue = sum,
                avgRevenuePerRental = avg,
                rentalCount = amounts.size.toLong(),
                revenuePercentage = 0.0,
                periodStart = LocalDate.now().minusDays(90),
                periodEnd = LocalDate.now()
            )
            revenueRepo.save(entity)
            logger.debug("Saved revenue: $entity")
        }
        logger.info("Revenue by vehicle model calculation completed.")
    }

    private fun calculateSeasonalTrends() {
        logger.info("Calculating seasonal revenue trends...")
        val orders = fetchAllPaymentOrders()
        val seasonal = mutableMapOf<Int, MutableMap<Int, BigDecimal>>()

        orders.forEach { o ->
            val r = safeFetchReservation(o.reservationId) ?: return@forEach
            val year = r.endDate.year
            val quarter = (r.endDate.monthValue - 1) / 3 + 1
            val mapQ = seasonal.computeIfAbsent(year) { mutableMapOf() }
            mapQ[quarter] = mapQ.getOrDefault(quarter, BigDecimal.ZERO) + o.amount
        }

        seasonalRepo.deleteAll()
        seasonal.forEach { (year, quarters) ->
            var prevRevenue = BigDecimal.ZERO
            quarters.toSortedMap().forEach { (q, revenue) ->
                val growth = if (prevRevenue > BigDecimal.ZERO) (revenue - prevRevenue).divide(prevRevenue, 6, BigDecimal.ROUND_HALF_UP).toDouble() * 100 else 0.0
                val entity = SeasonalRevenueTrendEntity(
                    year = year,
                    quarter = "Q$q",
                    totalRevenue = revenue,
                    growthPercentage = growth,
                    topPerformingModel = null
                )
                seasonalRepo.save(entity)
                logger.debug("Saved seasonal trend: $entity")
                prevRevenue = revenue
            }
        }
        logger.info("Seasonal revenue trends calculation completed.")
    }

    private fun calculateGpsTripAnalysis() {
        logger.info("Calculating GPS trip analysis...")
        val vehicles = fetchVehicles()
        gpsRepo.deleteAll()
        vehicles.forEach { v ->
            val entity = GpsTripAnalysisEntity(
                licensePlate = v.licensePlate,
                totalTrips = 0,
                avgTripDistance = 0.0,
                avgTripDuration = Duration.ZERO,
                totalDistance = 0.0,
                longestTrip = 0.0,
                periodStart = LocalDate.now().minusDays(90),
                periodEnd = LocalDate.now()
            )
            gpsRepo.save(entity)
            logger.debug("Saved GPS trip analysis: $entity")
        }
        logger.info("GPS trip analysis calculation completed.")
    }

    // ---------- REST Client Helpers ----------
    //@PreAuthorize("hasRole('service_account_reservation')")
    private fun fetchVehicles(): List<VehicleDTO> {
        logger.info("Fetching vehicles from reservation service...")
        return runCatching {
            val token = keycloakTokenService.getAccessToken()
            logger.info("Token used for REST call: ${token.take(20)}...")

            reservationRestClient.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/v1/vehicles/")
                        .queryParam("page", 0)
                        .queryParam("size", 10000)
                        .build()
                }
                .headers { headers -> headers.setBearerAuth(token) }
                .retrieve()
                .body(object : ParameterizedTypeReference<PageResponse<VehicleDTO>>() {})!!
                .content
        }.getOrElse {
            logger.error("Failed to fetch vehicles: ${it.message}")
            emptyList()
        }
    }

    private fun fetchReservations(): List<ReservationDTO> {
        logger.info("Fetching reservations from reservation service...")
        return runCatching {
            val token = keycloakTokenService.getAccessToken()
            reservationRestClient.get()
                .uri { it.path("/api/v1/reservations/").queryParam("page", 0).queryParam("size", 10000).build() }
                .headers { it.setBearerAuth(token) }
                .retrieve()
                .body(object : ParameterizedTypeReference<PageResponse<ReservationDTO>>() {})!!
                .content
        }.getOrElse {
            logger.error("Failed to fetch reservations: ${it.message}")
            emptyList()
        }
    }

    private fun fetchMaintenancesForVehicle(vehicleId: Long): List<MaintenanceDTO> {
        logger.info("Fetching maintenances for vehicle $vehicleId...")
        return runCatching {
            val token = keycloakTokenService.getAccessToken()
            reservationRestClient.get()
                .uri("/api/v1/vehicles/{id}/maintenances", vehicleId)
                .headers { it.setBearerAuth(token) }
                .retrieve()
                .body(object : ParameterizedTypeReference<List<MaintenanceDTO>>() {})
        }.getOrElse {
            logger.error("Failed to fetch maintenances for vehicle $vehicleId: ${it.message}")
            emptyList()
        } ?: emptyList()
    }

    //@PreAuthorize("hasRole('service_account_payment')")
    private fun fetchAllPaymentOrders(): List<PaymentOrderResponseDTO> {
        logger.info("Fetching payment orders from payment service...")
        return runCatching {
            val token = keycloakTokenService.getAccessToken()

            paymentRestClient.get()
                .uri { it.path("/api/v1/orders/").queryParam("page", 0).queryParam("size", 10000).build() }
                .headers { it.setBearerAuth(token) }
                .retrieve()
                .body(object : ParameterizedTypeReference<PageResponse<PaymentOrderResponseDTO>>() {})!!
                .content
        }.getOrElse {
            logger.error("Failed to fetch payment orders: ${it.message}")
            emptyList()
        }
    }

    private fun safeFetchReservation(reservationId: Long?): ReservationDTO? {
        if (reservationId == null) return null
        return runCatching {
            val token = keycloakTokenService.getAccessToken()

            reservationRestClient.get()
                .uri("/api/v1/reservations/{id}", reservationId)
                .headers { it.setBearerAuth(token) }
                .retrieve()
                .body(ReservationDTO::class.java)
        }.getOrElse {
            logger.error("Failed to fetch reservation $reservationId: ${it.message}")
            null
        }
    }
}
