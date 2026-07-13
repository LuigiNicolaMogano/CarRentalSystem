package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.dtos.toEntity
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.MaintenanceRepository
import it.polito.wa2.g01.reservationservice.repositories.ReservationRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.controllers.CarModelNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.LicensePlateAlreadyExistsException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.VinAlreadyExistsException
import it.polito.wa2.g01.reservationservice.entities.*
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime
import org.springframework.data.domain.PageImpl
import java.time.ZoneId

@Service
@Primary
@Transactional
@Validated
class VehicleServiceImpl(
    private val vehicleRepository: VehicleRepository,
    private val carModelRepository: CarModelRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val reservationRepository: ReservationRepository
) : VehicleService {

    private val logger = LoggerFactory.getLogger(VehicleServiceImpl::class.java)

    override fun getAllVehicles(
        availability: VehicleStatus?, //desired status
        kilometersTravelled: Long?,
        remainingFuel: Double?,
        totalFuel: Double?,
        modelId: Long?,
        pageable: Pageable
    ): Page<VehicleDTO> {
        logger.info("[getAllVehicles] Attempting to retrieve all vehicles")

        val dbPage = vehicleRepository.findAll(
            kilometersTravelled, remainingFuel, totalFuel, modelId, Pageable.unpaged()
        )
        val filtered = dbPage.content.filter { vehicle ->
            availability == null || this.getCurrentStatus(vehicle.id) == availability
        }

        val start = pageable.offset.toInt()
        val end = (start + pageable.pageSize).coerceAtMost(filtered.size)
        val pageContent = if (start < end) filtered.subList(start, end) else emptyList()

        return PageImpl(pageContent.map { it.toDTO() }, pageable, filtered.size.toLong())
    }



    override fun getVehicleById(id: Long): VehicleDTO {
        logger.info("[getVehicleById] Attempting to retrieve the vehicle with ID: $id")
        return vehicleRepository.findById(id)
            .orElseThrow {
                logger.warn("[getVehicleById] Vehicle with ID: $id not found")
                VehicleNotFoundException(id)
            }
            .toDTO()
    }

    override fun addVehicle(@Valid vehicleDTO: VehicleDTO): VehicleDTO {
        logger.info("[addVehicle] Attempting to add a new vehicle with license plate: ${vehicleDTO.licensePlate} and VIN: ${vehicleDTO.vin}")


        if (vehicleRepository.existsByLicensePlate(vehicleDTO.licensePlate)) {
            logger.warn("[addVehicle] Conflict: A vehicle with license plate: ${vehicleDTO.licensePlate} already exist ")
            throw LicensePlateAlreadyExistsException(vehicleDTO.licensePlate)
        }else if(vehicleRepository.existsByVin( vehicleDTO.vin)){
            logger.warn("[addVehicle] Conflict: A vehicle with VIN: ${vehicleDTO.vin} already exist")
            throw VinAlreadyExistsException(vehicleDTO.vin)
        }else {
            val vehicleNew=vehicleRepository.save(vehicleDTO.toEntity(carModelRepository))
            logger.info("[addVehicle] Vehicle with ID: ${vehicleNew.id}, license plate: ${vehicleNew.licensePlate}, and VIN: ${vehicleNew.vin} has been successfully added ")
            return vehicleNew.toDTO()
        }
    }



    override fun updateVehicleById(id: Long, vehicleDTO: VehicleDTO): VehicleDTO {
        val vehicle = vehicleRepository.findById(id)
            .orElseThrow {
                logger.warn("[updateVehicleById] Vehicle with ID: $id not found")
                VehicleNotFoundException(id)
            }

        val carModel = carModelRepository.findById(vehicleDTO.model.id!!)
            .orElseThrow {
                logger.warn("[updateVehicleById] Car model with id $vehicleDTO.modelId not found")
                CarModelNotFoundException(vehicleDTO.model.id!!)
            }


        // Check whether licencePlate or vin have changed

        if (vehicle.licensePlate != vehicleDTO.licensePlate) {
            if (vehicleRepository.existsByLicensePlate(vehicleDTO.licensePlate)) {
                logger.warn("\"[updateVehicleById] License plate '${vehicleDTO.licensePlate}' already exists in the system.\"")
                throw LicensePlateAlreadyExistsException(vehicleDTO.licensePlate)
            }
        }

        if (vehicle.vin != vehicleDTO.vin) {
            if (vehicleRepository.existsByVin(vehicleDTO.vin)) {
                logger.warn("\"[updateVehicleById] VIN '${vehicleDTO.vin}' already exists in the system.\"")
                throw VinAlreadyExistsException(vehicleDTO.vin)
            }
        }


        // Proceed to update
        vehicle.update(vehicleDTO, carModel)

        return vehicleRepository.save(vehicle).toDTO()

    }


    override fun deleteVehicleById(id: Long) {
        logger.info("[deleteVehicleById] Attempting to delete vehicle with ID: $id")
        if (!vehicleRepository.existsById(id)) {
            logger.warn("[deleteVehicleById] Vehicle with ID: $id not found, cannot delete")
            throw VehicleNotFoundException(id)
        }
        vehicleRepository.deleteById(id)
        logger.info("[deleteVehicleById] Vehicle with ID: $id has been successfully deleted")
    }

    /*override fun findAvailableVehicles(startDate: LocalDateTime, endDate: LocalDateTime, model: String?, pageable: Pageable): Page<VehicleDTO> {
        logger.info("[findAvailableVehicles] Attempting to find a available vehicles")
        val vehicles = vehicleRepository.findAvailableVehicles(startDate.minusMinutes(30), endDate, model, pageable)
        return vehicles.map { it.toDTO() }
    }*/


    override fun findAvailableVehicles(
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        model: String?,
        pageable: Pageable
    ): Page<VehicleDTO> {
        logger.info("[findAvailableVehicles] Searching available vehicles from $startDate to $endDate, model=$model")

        val candidates = vehicleRepository.findAvailableVehicles(startDate, endDate, model, pageable)

        val filtered = candidates.content.filter { vehicle ->
            val reservations = reservationRepository.findByVehicleId(vehicle.id, Pageable.unpaged()).content

            val blockingStatuses = setOf(
                ReservationStatus.CREATED,
                ReservationStatus.DELIVERABLE,
                ReservationStatus.PICKED_UP,
                ReservationStatus.DELAYED
            )

            reservations
                .asSequence()
                .filter { r -> r.status in blockingStatuses }
                .none { r ->
                    r.startDate < endDate && r.effectiveEnd() > startDate
                }
        }

        return PageImpl(
            filtered.map { it.toDTO() },
            pageable,
            filtered.size.toLong()
        )
    }



    override fun getCurrentStatus(id: Long): VehicleStatus {
        val now = LocalDateTime.now(ZoneId.of("Europe/Rome"))
        logger.info("[getCurrentStatus] NOW: $now")

        logger.info("[getCurrentStatus] Checking maintenances of vehicle with ID: $id")
        val hasActiveMaintenance = maintenanceRepository.existsByVehicleIdAndStatus(
            id,
            listOf(MaintenanceStatus.SCHEDULED, MaintenanceStatus.IN_PROGRESS),
            now.toLocalDate()
        )
        if (hasActiveMaintenance) {
            logger.info("[getCurrentStatus] Vehicle with ID: $id is in MAINTENANCE")
            return VehicleStatus.MAINTENANCE
        }

        logger.info("[getCurrentStatus] Checking reservations of vehicle with ID: $id")
        val hasActiveReservation = reservationRepository.existsByVehicleIdAndStatus(
            id,
            listOf(ReservationStatus.CREATED, ReservationStatus.DELIVERABLE, ReservationStatus.PICKED_UP),
            now
        )
        if (hasActiveReservation) {
            logger.info("[getCurrentStatus] Vehicle with ID: $id is RENTED")
            return VehicleStatus.RENTED
        }

        logger.info("[getCurrentStatus] Vehicle with ID: $id is AVAILABLE")
        return VehicleStatus.AVAILABLE
    }
}