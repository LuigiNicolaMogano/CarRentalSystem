package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import jakarta.validation.Valid
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Service
@Validated
interface CarModelService {

    fun getAllModels(
        airConditioning: Boolean? = null,
        brand: String? = null,
        category: String? = null,
        dailyPrice: Double? = null,
        doorNumber: Int? = null,
        drivetrain: Drivetrain? = null,
        engineType: EngineType? = null,
        infotainmentOptions: String? = null,
        luggageCapacity: Int? = null,
        model: String? = null,
        modelYear: Int? = null,
        motorDisplacement: Int? = null,
        safetyFeatures: String? = null,
        seatingCapacity: Int? = null,
        segment: String? = null,
        transmissionType: TransmissionType?,
        pageable: Pageable
    ): Page<CarModelDTO>

    fun getCarModelById(id: Long): CarModelDTO
    fun createModel(@Valid carModelDTO: CarModelDTO): CarModelDTO
    fun updateModel(id: Long, @Valid carModelDTO: CarModelDTO): CarModelDTO?
    fun deleteModel(id: Long)
}