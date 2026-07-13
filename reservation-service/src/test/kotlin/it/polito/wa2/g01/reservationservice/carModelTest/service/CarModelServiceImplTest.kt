package it.polito.wa2.g01.reservationservice.carModelTest.service

import io.mockk.*
import it.polito.wa2.g01.reservationservice.controllers.CarModelBrandConflictException
import it.polito.wa2.g01.reservationservice.controllers.CarModelNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.services.CarModelServiceImpl
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.*
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.util.*

open class CarModelServiceImplTests {

    private lateinit var carModelRepository: CarModelRepository
    private lateinit var carModelService: CarModelServiceImpl
    private lateinit var carModel: CarModel
    private lateinit var carModelDTO: CarModelDTO

    @BeforeEach
    fun setup() {
        carModelRepository = mockk()
        carModelService = CarModelServiceImpl(carModelRepository)

        carModel = CarModel(
            id = 1L,
            brand = "Tesla",
            model = "Model S",
            modelYear = 2023,
            description = "Electric luxury sedan",
            image = "car-1.jpg",
            segment = "E",
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 500,
            category = "Sedan",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Premium audio",
            safetyFeatures = "AutoPilot",
            dailyPrice = 149.99
        )

        carModelDTO = carModel.toDTO()
    }


    /*****************************
        GET CAR MODEL BY ID TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getCarModelById returns CarModelDTO`() {
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)

        val result = carModelService.getCarModelById(1L)

        assertEquals(carModel.toDTO(), result)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getCarModelById throws CarModelNotFoundException if not found`() {
        every { carModelRepository.findById(1L) } returns Optional.empty()

        assertThrows(CarModelNotFoundException::class.java) {
            carModelService.getCarModelById(1L)
        }
    }



    /*****************************
        CREATE CAR MODEL TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `createModel saves and returns CarModelDTO`() {
        val dto = carModel.toDTO()
        every { carModelRepository.existsByModelAndBrand(dto.model, dto.brand) } returns false
        every { carModelRepository.save(any()) } returns carModel

        val result = carModelService.createModel(dto)

        assertEquals(dto, result)
        verify { carModelRepository.save(any()) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `createModel throws CarModelBrandConflictException if model-brand already exists`() {
        val dto = carModel.toDTO()
        every { carModelRepository.existsByModelAndBrand(dto.model, dto.brand) } returns true

        assertThrows(CarModelBrandConflictException::class.java) {
            carModelService.createModel(dto)
        }
    }


    /*****************************
        UPDATE CAR MODEL TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `updateModel updates and returns CarModelDTO`() {
        val updatedDTO = carModelDTO.copy(model = "Model X", description = "Updated description")

        every { carModelRepository.findCarModelById(1L) } returns carModel
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)
        every { carModelRepository.existsByModelAndBrand(updatedDTO.model, updatedDTO.brand) } returns false
        every { carModelRepository.save(any()) } answers { firstArg() }

        val result = carModelService.updateModel(1L, updatedDTO)

        assertNotNull(result)
        assertEquals("Model X", result?.model)
        assertEquals("Updated description", result?.description)
        verify { carModelRepository.save(any()) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateModel throws CarModelBrandConflictException on conflict`() {
        val updatedDTO = carModelDTO.copy(model = "Model 3")

        every { carModelRepository.findCarModelById(1L) } returns carModel
        every { carModelRepository.existsByModelAndBrand(updatedDTO.model, updatedDTO.brand) } returns true

        assertThrows(CarModelBrandConflictException::class.java) {
            carModelService.updateModel(1L, updatedDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateModel throws CarModelNotFoundException if model not found`() {
        val dto = carModel.toDTO()
        every { carModelRepository.findCarModelById(1L) } returns null

        assertThrows(CarModelNotFoundException::class.java) {
            carModelService.updateModel(1L, dto)
        }
    }



    /*****************************
        DELETE CAR MODEL TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `deleteModel removes existing model`() {
        every { carModelRepository.existsById(1L) } returns true
        every { carModelRepository.deleteById(1L) } just Runs

        carModelService.deleteModel(1L)

        verify { carModelRepository.deleteById(1L) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `deleteModel throws CarModelNotFoundException if not found`() {
        every { carModelRepository.existsById(1L) } returns false

        assertThrows(CarModelNotFoundException::class.java) {
            carModelService.deleteModel(1L)
        }
    }




    /*****************************
        GET ALL CAR MODELS TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getAllModels returns paged CarModelDTO list`() {
        val pageable = PageRequest.of(0, 10)
        val page = PageImpl(listOf(carModel))

        every {
            carModelRepository.findByFilter(
                any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(),
                any(), any()
            )
        } returns page

        val result = carModelService.getAllModels(
            null, null, null, null, null,
            null, null, null, null, null,
            null, null, null, null, null,
            null, pageable
        )

        assertEquals(1, result.content.size)
        assertEquals(carModel.toDTO(), result.content.first())
    }
}
