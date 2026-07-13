package it.polito.wa2.g01.reservationservice.repositories

import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Repository
interface CarModelRepository : JpaRepository<CarModel, Long> {
    fun existsByModelAndBrand(model: String, brand: String): Boolean

    fun findCarModelById(id: Long): CarModel?

    @Query("""
SELECT c FROM CarModel c WHERE
(:airConditioning IS NULL OR c.airConditioning = :airConditioning) AND

(COALESCE(:brand, '') = '' OR LOWER(c.brand) LIKE LOWER(CONCAT('%', :brand, '%'))) AND
(COALESCE(:category, '') = '' OR LOWER(c.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND
(:dailyPrice IS NULL OR c.dailyPrice = :dailyPrice) AND
(:doorNumber IS NULL OR c.doorNumber = :doorNumber) AND
(:drivetrain IS NULL OR c.drivetrain = :drivetrain) AND
(:engineType IS NULL OR c.engineType = :engineType) AND

(COALESCE(:infotainmentOptions, '') = '' OR LOWER(c.infotainmentOptions) LIKE LOWER(CONCAT('%', :infotainmentOptions, '%'))) AND
(:luggageCapacity IS NULL OR c.luggageCapacity = :luggageCapacity) AND
(COALESCE(:model, '') = '' OR LOWER(c.model) LIKE LOWER(CONCAT('%', :model, '%'))) AND

(:modelYear IS NULL OR c.modelYear = :modelYear) AND
(:motorDisplacement IS NULL OR c.motorDisplacement = :motorDisplacement) AND
(COALESCE(:safetyFeatures, '') = '' OR LOWER(c.safetyFeatures) LIKE LOWER(CONCAT('%', :safetyFeatures, '%'))) AND
(:seatingCapacity IS NULL OR c.seatingCapacity = :seatingCapacity) AND
(COALESCE(:segment, '') = '' OR LOWER(c.segment) LIKE LOWER(CONCAT('%', :segment, '%'))) AND

(:transmissionType IS NULL OR c.transmissionType = :transmissionType)
""")
    fun findByFilter(
        @Param("airConditioning") airConditioning: Boolean?,
        @Param("brand") brand: String?,
        @Param("category") category: String?,
        @Param("dailyPrice") dailyPrice: Double?,
        @Param("doorNumber") doorNumber: Int?,
        @Param("drivetrain") drivetrain: Drivetrain?,
        @Param("engineType") engineType: EngineType?,
        @Param("infotainmentOptions") infotainmentOptions: String?,
        @Param("luggageCapacity") luggageCapacity: Int?,
        @Param("model") model: String?,
        @Param("modelYear") modelYear: Int?,
        @Param("motorDisplacement") motorDisplacement: Int?,
        @Param("safetyFeatures") safetyFeatures: String?,
        @Param("seatingCapacity") seatingCapacity: Int?,
        @Param("segment") segment: String?,
        @Param("transmissionType") transmissionType: TransmissionType?,
        pageable: Pageable
    ): Page<CarModel>

}

