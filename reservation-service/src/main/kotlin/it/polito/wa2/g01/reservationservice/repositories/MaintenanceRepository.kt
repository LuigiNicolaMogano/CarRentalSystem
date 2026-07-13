package it.polito.wa2.g01.reservationservice.repositories

import it.polito.wa2.g01.reservationservice.entities.Maintenance
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate

@Repository
interface MaintenanceRepository : JpaRepository<Maintenance, Long>, JpaSpecificationExecutor<Maintenance>{



    // Check if there are any maintenance records for a vehicle with the specified status
    @Query("""
    SELECT COUNT(m) > 0 
    FROM Maintenance m
    WHERE m.vehicle.id = :vehicleId
      AND m.status IN :statuses
      AND m.startDate <= :now
      AND (m.endDate IS NULL OR m.endDate >= :now)
""")
    fun existsByVehicleIdAndStatus(
        @Param("vehicleId") vehicleId: Long,
        @Param("statuses") statuses: List<MaintenanceStatus>,
        @Param("now") now: LocalDate
    ): Boolean
}
