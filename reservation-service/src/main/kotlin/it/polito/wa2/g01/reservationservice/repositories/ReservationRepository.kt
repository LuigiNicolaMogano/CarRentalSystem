package it.polito.wa2.g01.reservationservice.repositories

import it.polito.wa2.g01.reservationservice.entities.Reservation
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface ReservationRepository : JpaRepository<Reservation, Long> {

    fun findByCustomerId(customerId: Long, pageable: Pageable): Page<Reservation>
    fun findByVehicleId(vehicleId: Long, pageable: Pageable): Page<Reservation>

    @Query(
        """
    SELECT r FROM Reservation r
    WHERE (:vehicleId IS NULL OR r.vehicle.id = :vehicleId)
      AND (:customerId IS NULL OR r.customerId = :customerId)
      AND (:status IS NULL OR r.status = :status)
      AND (COALESCE(:startDate, r.startDate) <= r.startDate)
      AND (COALESCE(:endDate, r.endDate) >= r.endDate)
    """
    )
    fun findAllByFilters(
        @Param("vehicleId") vehicleId: Long?,
        @Param("customerId") customerId: Long?,
        @Param("status") status: ReservationStatus?,
        @Param("startDate") startDate: LocalDateTime?,
        @Param("endDate") endDate: LocalDateTime?,
        pageable: Pageable
    ): Page<Reservation>

    // Check if there are any reservations for a vehicle with the specified status
    @Query("""
    SELECT COUNT(r) > 0 
    FROM Reservation r
    WHERE r.vehicle.id = :vehicleId
      AND r.status IN :statuses
      AND r.startDate <= :now
      AND r.endDate > :now
""")
    fun existsByVehicleIdAndStatus(
        @Param("vehicleId") vehicleId: Long,
        @Param("statuses") statuses: List<ReservationStatus>,
        @Param("now") now: LocalDateTime
    ): Boolean


    @Query("""
    SELECT r FROM Reservation r
    WHERE r.vehicle.id = :vehicleId
      AND r.status = :status
      AND r.startDate >= :originalEndDate
      AND r.startDate < :newEndDate
""")
    fun findImpactedReservations(
        vehicleId: Long,
        originalEndDate: LocalDateTime,
        newEndDate: LocalDateTime,
        status: ReservationStatus = ReservationStatus.CREATED
    ): List<Reservation>


}
