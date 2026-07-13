package it.polito.wa2.g01.reservationservice.carModelTest.service

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.controllers.CarModelBrandConflictException
import it.polito.wa2.g01.reservationservice.controllers.CarModelNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.services.CarModelService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional

@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class CarModelServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var carModelService: CarModelService


    private fun buildCarModelDTO(brand: String = "Tesla", model: String = "Model S") = CarModelDTO(
        brand = brand,
        model = model,
        modelYear = 2022,
        description = "Electric Sedan",
        image = "",
        segment = "D",
        doorNumber = 4,
        seatingCapacity = 5,
        luggageCapacity = 425,
        category = "Premium",
        engineType = EngineType.Electric,
        transmissionType = TransmissionType.Automatic,
        drivetrain = Drivetrain.RWD,
        motorDisplacement = 500,
        airConditioning = true,
        infotainmentOptions = "Touchscreen, Bluetooth",
        safetyFeatures = "Autopilot, ABS",
        dailyPrice = 100.0
    )

    @Test
    @Transactional
    @Rollback
    fun `create and fetch a car model`() {
        val dto = buildCarModelDTO()
        val created = carModelService.createModel(dto)

        Assertions.assertNotNull(created.id)
        Assertions.assertEquals(dto.model, created.model)

        val fetched = carModelService.getCarModelById(created.id!!)
        Assertions.assertEquals(created.id, fetched.id)
    }

    @Test
    @Transactional
    @Rollback
    fun `create duplicate model-brand should throw exception`() {
        val dto = buildCarModelDTO()
        carModelService.createModel(dto)

        assertThrows<CarModelBrandConflictException> {
            carModelService.createModel(dto)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `get all models with filtering returns correct result`() {
        carModelService.createModel(buildCarModelDTO("Tesla", "Model S"))
        carModelService.createModel(buildCarModelDTO("BMW", "i4"))
        carModelService.createModel(buildCarModelDTO("Audi", "eTron"))

        val result = carModelService.getAllModels(
            brand = "BMW",
            model = null,
            segment = null,
            airConditioning = null,
            category = null,
            dailyPrice = null,
            doorNumber = null,
            drivetrain = null,
            engineType = null,
            infotainmentOptions = null,
            luggageCapacity = null,
            modelYear = null,
            motorDisplacement = null,
            safetyFeatures = null,
            seatingCapacity = null,
            transmissionType = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(2, result.totalElements)
        Assertions.assertEquals("BMW", result.content.first().brand)
    }

    @Test
    @Transactional
    @Rollback
    fun `update a car model successfully`() {
        val dto = buildCarModelDTO()
        val created = carModelService.createModel(dto)

        val updatedDTO = dto.copy(model = "Model S+", brand = "Tesla")
        val updated = carModelService.updateModel(created.id!!, updatedDTO)

        Assertions.assertEquals("Model S+", updated!!.model)
    }

    @Test
    @Transactional
    @Rollback
    fun `delete a car model successfully`() {
        val dto = buildCarModelDTO()
        val created = carModelService.createModel(dto)

        carModelService.deleteModel(created.id!!)

        assertThrows<CarModelNotFoundException> {
            carModelService.getCarModelById(created.id!!)
        }
    }
}