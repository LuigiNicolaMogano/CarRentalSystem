package it.polito.wa2.g01.reservationservice.services


import it.polito.wa2.g01.reservationservice.entities.Maintenance
import it.polito.wa2.g01.reservationservice.repositories.MaintenanceRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.controllers.MaintenanceNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.*
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Page
import org.springframework.stereotype.Service
import java.time.LocalDate
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.springframework.data.jpa.domain.Specification
import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import java.time.LocalDateTime
import org.springframework.context.annotation.Lazy

@Service
@Primary
@Transactional
@Validated
class MaintenanceServiceImpl(
    private val maintenanceRepository: MaintenanceRepository,
    private val vehicleRepository: VehicleRepository,
    @Lazy private val reservationService: ReservationService,
    private val reservationEventService: ReservationEventService
): MaintenanceService {

    private val logger = LoggerFactory.getLogger(MaintenanceServiceImpl::class.java)

    override fun getAllMaintenances(
        vehicleId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?,
        status: String?,
        pageable: Pageable,
    ): Page<MaintenanceDTO> {
        logger.info("[getAllMaintenances] Attempting to retrieve all maintenances")

        val spec = Specification<Maintenance> { root, query, cb ->
            val predicates = mutableListOf<Predicate>()

            // Mandatory filter: vehicleId
            predicates.add(cb.equal(root.get<Any>("vehicle").get<Any>("id"), vehicleId))

            // Optional filters
            startDate?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), it))
            }

            endDate?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), it))
            }

            status?.let {
                predicates.add(cb.equal(root.get<String>("status"), it))
            }

            cb.and(*predicates.toTypedArray())
        }

        return maintenanceRepository.findAll(spec, pageable).map { it.toDTO() }
    }



    override fun getMaintenanceById(vehicleId: Long, maintenanceId: Long): MaintenanceDTO {
        logger.info("[getMaintenanceById] Attempting to retrieve a maintenance record for vehicle ID: $vehicleId")

        if (!vehicleRepository.existsById(vehicleId)) {
            logger.warn("[getMaintenanceById] No vehicle with id $vehicleId exists.")
            throw VehicleNotFoundException(vehicleId)
        }

        return maintenanceRepository.findById(maintenanceId)
            .filter { it.vehicle.id == vehicleId }
            .orElseThrow {
                logger.warn("[getMaintenanceById] Maintenance with id $maintenanceId not found for vehicle $vehicleId")
                MaintenanceNotFoundException(maintenanceId, vehicleId)
            }
            .toDTO()
    }

    //@@@@@
    override fun createMaintenance(
        vehicleId: Long,
        maintenanceDTO: MaintenanceDTO
    ): MaintenanceResponseDTO {
        logger.info("[createVehicleProblem] Creating maintenance and managing impacted reservations for vehicle ID: $vehicleId")

        // 1) Verify vehicle
        val vehicle = vehicleRepository.findById(vehicleId).orElseThrow {
            logger.warn("[createVehicleProblem] Vehicle with ID: $vehicleId not found")
            VehicleNotFoundException(vehicleId)
        }

        // 2) Create maintenance
        val maintenance = Maintenance(
            status = maintenanceDTO.status,
            startDate = maintenanceDTO.startDate,
            endDate = maintenanceDTO.endDate,
            description = maintenanceDTO.description,
            vehicle = vehicle
        )
        val savedMaintenance = maintenanceRepository.save(maintenance)
        val savedMaintenanceDTO = savedMaintenance.toDTO()

        logger.info("[createVehicleProblem] Maintenance created with ID: ${savedMaintenance.id} for vehicle ID: $vehicleId")

        // 3) Find impacted reservations
        val impactedReservations = reservationService.getAllReservations(
            vehicleId,
            customerId = null,
            ReservationStatus.CREATED,
            maintenanceDTO.startDate.atStartOfDay(),
            maintenanceDTO.endDate?.atStartOfDay(),
            PageRequest.of(0, 1000)
        )

        val createdReservations = mutableListOf<ReservationCreateDTO>()

        // 4) Handle each impacted reservation
        for (res in impactedReservations) {
            reservationService.cancelReservation(res.id!!, vehicleId)

            val vehicles = vehicleRepository.findAvailableVehicles(
                maintenance.startDate.atStartOfDay(),
                maintenance.endDate!!.atStartOfDay(),
                null,
                Pageable.unpaged()
            )

            val alternativeVehicle = vehicles.content.firstOrNull()

            if (alternativeVehicle != null) {
                logger.info("[createVehicleProblem] Found alternative vehicle ${alternativeVehicle.id} for reassignment")

                val reservationDTO = ReservationCreateDTO(
                    customerId = res.customerId,
                    vehicleId = alternativeVehicle.id,
                    startDate = res.startDate,
                    endDate = res.endDate,
                    status = ReservationStatus.CREATED,
                    paid = res.paid,
                    createdAt = LocalDateTime.now(),
                    pickupDeadline = res.pickupDeadline
                )

                reservationService.createReservation(reservationDTO)
                createdReservations.add(reservationDTO)
            }

            // 5) Notify about reassignment or cancellation
            reservationEventService.handleVehicleReassignment(
                VehicleReassignmentEvent(
                    reservationId = res.id!!,
                    customerId = res.customerId,
                    oldVehicleId = vehicleId,
                    newVehicleId = alternativeVehicle?.id,
                    reason = maintenance.description,
                ),
                res.customerId
            )
        }

        logger.info("[createVehicleProblem] Completed maintenance + reassignment flow for vehicle ID: $vehicleId")

        return MaintenanceResponseDTO(
            maintenance = savedMaintenanceDTO,
            reassignedReservations = createdReservations
        )
    }




    override fun updateMaintenance(
        vehicleId: Long,
        maintenanceId: Long,
        @Valid maintenanceDTO: MaintenanceDTO
    ): MaintenanceDTO {
        logger.info("[updateMaintenance] Attempting to update maintenance record with ID: $maintenanceId for vehicle ID: $vehicleId")

        if (!vehicleRepository.existsById(vehicleId)) {
            logger.warn("[updateMaintenance] Vehicle with ID: $vehicleId not found, cannot update maintenance")
            throw VehicleNotFoundException(vehicleId)
        }

        val existing = maintenanceRepository.findById(maintenanceId)
            .filter { it.vehicle.id == vehicleId }
            .orElseThrow {
                logger.warn("[updateMaintenance] Maintenance record with ID: $maintenanceId not found for vehicle ID: $vehicleId")
                MaintenanceNotFoundException(maintenanceId, vehicleId)
            }


        existing.status = maintenanceDTO.status
        existing.startDate = maintenanceDTO.startDate
        existing.endDate = maintenanceDTO.endDate
        existing.description = maintenanceDTO.description

        val savedMaintenance = maintenanceRepository.save(existing).toDTO()
        logger.info("[updateMaintenance] Maintenance record with ID: $maintenanceId for vehicle ID: $vehicleId has been successfully updated ")
        return savedMaintenance

    }


}