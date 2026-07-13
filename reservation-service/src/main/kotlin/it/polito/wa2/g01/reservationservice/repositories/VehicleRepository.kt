package it.polito.wa2.g01.reservationservice.repositories

import it.polito.wa2.g01.reservationservice.entities.Vehicle
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDateTime

@Repository
interface VehicleRepository : JpaRepository<Vehicle, Long> {

    fun existsByLicensePlate(licensePlate: String): Boolean
    fun existsByVin( vin: String): Boolean

    @Query("SELECT v FROM Vehicle v WHERE " +
            "(:kilometersTravelled IS NULL OR v.kilometersTravelled <= :kilometersTravelled) AND " +
            "(:remainingFuel IS NULL OR v.remainingFuel >= :remainingFuel) AND " +
            "(:totalFuel IS NULL OR v.totalFuel = :totalFuel)  AND " +
            "(:modelId IS NULL OR v.model.id = :modelId)  ")
    fun findAll(
        @Param("kilometersTravelled") kilometersTravelled: Long?,
        @Param("remainingFuel") remainingFuel: Double?,
        @Param("totalFuel") totalFuel: Double?,
        @Param("modelId") modelId: Long?,
        pageable: Pageable
    ): Page<Vehicle>


    /*** Retrieves vehicles not in maintenance (available or rented) for the specified rental period, excluding those with
    reservations or maintenance that overlap in time and have a status of "CREATED" or "DELIVERABLE"

    -- Check if the vehicle is under maintenance in 'SCHEDULED' or 'IN_PROGRESS' statuses
    -- Check if the vehicle is already reserved in 'CREATED' or 'DELIVERABLE' statuses
        -- If a customer ID is provided, we allow the same customer to edit their reservation (excluding the reservation of the customer if they are editing)
    ***/
    @Query("""
    SELECT v FROM Vehicle v
    WHERE NOT EXISTS (
        SELECT 1 
        FROM Maintenance m
        WHERE m.vehicle.id = v.id
          AND m.status IN ('SCHEDULED', 'IN_PROGRESS') 
          AND m.startDate < :to
          AND (m.endDate IS NULL OR m.endDate > :from)
    )
    AND NOT EXISTS (
        SELECT 1 
        FROM Reservation r
        WHERE r.vehicle.id = v.id
          AND r.status IN ('CREATED', 'DELIVERABLE', 'PICKED_UP')
          AND r.startDate < :to
          AND COALESCE(r.actualEndDate, r.endDate) > :from
          AND (:customerId IS NULL OR r.customerId != :customerId)  
    )
    AND (:model IS NULL OR v.model.model = :model)
""")
    fun findAvailableVehicles(
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime,
        @Param("model") model: String?,
        pageable: Pageable,
        @Param("customerId") customerId: Long? = null,  // Optional customer ID to handle updates
    ): Page<Vehicle>





}
