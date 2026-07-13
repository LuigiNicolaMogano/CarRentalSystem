package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.controllers.CarModelBrandConflictException
import it.polito.wa2.g01.reservationservice.controllers.CarModelNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.dtos.toEntity
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Primary
@Transactional
@Validated
class CarModelServiceImpl(private val carModelRepository: CarModelRepository): CarModelService {

    private val logger = LoggerFactory.getLogger(CarModelServiceImpl::class.java)

    override fun getAllModels(
        airConditioning: Boolean?,
        brand: String?,
        category: String?,
        dailyPrice: Double?,
        doorNumber: Int?,
        drivetrain: Drivetrain?,
        engineType: EngineType?,
        infotainmentOptions: String?,
        luggageCapacity: Int?,
        model: String?,
        modelYear: Int?,
        motorDisplacement: Int?,
        safetyFeatures: String?,
        seatingCapacity: Int?,
        segment: String?,
        transmissionType: TransmissionType?,
        pageable: Pageable
    ): Page<CarModelDTO> {
        logger.info("[getAllModels] Fetching models with filters: brand='{}', model='{}', segment='{}'", brand, model, segment)
        return carModelRepository.findByFilter(
            airConditioning, brand, category, dailyPrice, doorNumber, drivetrain,
            engineType, infotainmentOptions, luggageCapacity, model, modelYear,
            motorDisplacement, safetyFeatures, seatingCapacity, segment, transmissionType,
            pageable
        ).map { it.toDTO() }
    }

    override fun getCarModelById(id: Long): CarModelDTO {
        logger.info("[getCarModelById] Fetching car model with ID={}", id)
        return carModelRepository.findById(id)
            .orElseThrow {
                logger.warn("[getCarModelById] Car model with ID: $id not found in getCarModelById")
                CarModelNotFoundException(id)
            }
            .toDTO()
    }

    override fun createModel(@Valid carModelDTO: CarModelDTO): CarModelDTO {
        logger.info("[createModel] Attempting to create a new car model: ${carModelDTO.model}, Brand: ${carModelDTO.brand}")
        if (carModelRepository.existsByModelAndBrand(carModelDTO.model, carModelDTO.brand)) {
            logger.warn("[createModel] Conflict: Model '${carModelDTO.model}' with Brand '${carModelDTO.brand}' already exists.")
            throw CarModelBrandConflictException(carModelDTO.model, carModelDTO.brand)
        } else {
            logger.info("[createModel] No couple model: ${carModelDTO.model}, Brand: ${carModelDTO.brand} found")
            val carModel = carModelRepository.save(carModelDTO.toEntity())
            logger.info("[createModel] Car model with ID: ${carModel.id}, Model: ${carModel.model}, Brand: ${carModel.brand} has been successfully created ")
            return carModel.toDTO()
        }
    }

    override fun updateModel(id: Long, @Valid carModelDTO: CarModelDTO): CarModelDTO? {
        logger.info("[updateModel] Attempting to update car model with ID: $id")
        val carModel = carModelRepository.findCarModelById(id)
        if (carModel == null) {
            logger.warn("[updateModel] Car model with ID: $id not found in update")
            throw CarModelNotFoundException(id)
        }

        if (carModel.brand != carModelDTO.brand || carModel.model != carModelDTO.model) {
            if (carModelRepository.existsByModelAndBrand(carModelDTO.model, carModelDTO.brand)) {
                logger.warn("[updateModel] Conflict: Model '${carModelDTO.model}' with Brand '${carModelDTO.brand}' already exists, cannot update.")
                throw CarModelBrandConflictException(carModelDTO.model, carModelDTO.brand)
            }
        }

        val existing = carModelRepository.findById(id).orElseThrow {
            logger.warn("[updateModel] Car model with ID: $id not found in updateModel function")
            CarModelNotFoundException(id)
        }

        existing.brand = carModelDTO.brand
        existing.model = carModelDTO.model
        existing.modelYear = carModelDTO.modelYear
        existing.description = carModelDTO.description
        existing.image = carModelDTO.image
        existing.segment = carModelDTO.segment
        existing.doorNumber = carModelDTO.doorNumber
        existing.seatingCapacity = carModelDTO.seatingCapacity
        existing.luggageCapacity = carModelDTO.luggageCapacity
        existing.category = carModelDTO.category
        existing.engineType = carModelDTO.engineType
        existing.transmissionType = carModelDTO.transmissionType
        existing.drivetrain = carModelDTO.drivetrain
        existing.motorDisplacement = carModelDTO.motorDisplacement
        existing.airConditioning = carModelDTO.airConditioning
        existing.infotainmentOptions = carModelDTO.infotainmentOptions ?: existing.infotainmentOptions
        existing.safetyFeatures = carModelDTO.safetyFeatures
        existing.dailyPrice = carModelDTO.dailyPrice

        return carModelRepository.save(existing).toDTO()
    }

    override fun deleteModel(id: Long) {
        logger.info("[deleteModel] Attempting to delete car model with ID: $id")
        if (!carModelRepository.existsById(id)) {
            logger.warn("[deleteModel] Car model with ID: $id not found, cannot delete")
            throw CarModelNotFoundException(id)
        }
        carModelRepository.deleteById(id)
        logger.info("[deleteModel] Car model with ID: $id has been successfully deleted")
    }
}
