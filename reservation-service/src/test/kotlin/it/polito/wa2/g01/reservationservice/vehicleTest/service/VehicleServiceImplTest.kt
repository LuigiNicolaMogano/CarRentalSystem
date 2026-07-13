package it.polito.wa2.g01.reservationservice.vehicleTest.service

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import it.polito.wa2.g01.reservationservice.controllers.LicensePlateAlreadyExistsException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.VinAlreadyExistsException
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.dtos.toEntity
import it.polito.wa2.g01.reservationservice.entities.*
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.MaintenanceRepository
import it.polito.wa2.g01.reservationservice.repositories.ReservationRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.VehicleService
import it.polito.wa2.g01.reservationservice.services.VehicleServiceImpl
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.Optional

open class VehicleServiceImplTest {

    private lateinit var vehicleRepository: VehicleRepository
    private lateinit var carModelRepository: CarModelRepository
    private lateinit var maintenanceRepository: MaintenanceRepository
    private lateinit var reservationRepository: ReservationRepository

    private lateinit var vehicleService: VehicleService

    private lateinit var vehicle: Vehicle
    private lateinit var vehicleDTO: VehicleDTO
    private lateinit var carModel: CarModel
    private lateinit var carModelDTO: CarModelDTO

    @BeforeEach
    fun setup() {
        vehicleRepository = mockk()
        carModelRepository = mockk()
        maintenanceRepository = mockk()
        reservationRepository = mockk()
        vehicleService = VehicleServiceImpl(vehicleRepository, carModelRepository,maintenanceRepository, reservationRepository)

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

        vehicle = Vehicle(
            id = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )

        vehicleDTO = vehicle.toDTO()
    }

    private fun mockVehicleSaveSuccess() {
        every { vehicleRepository.existsByLicensePlate(any()) } returns false
        every { vehicleRepository.existsByVin(any()) } returns false
        every { carModelRepository.findById(any()) } returns Optional.of(carModel)
        every { vehicleRepository.save(any()) } returns vehicle
    }


    /*****************************
        GET ALL VEHICLES TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getAllVehicles returns paginated vehicle list`() {
        val pageable = PageRequest.of(0, 10)
        every {
            vehicleRepository.findAll(null, null, null, Pageable.unpaged()
            )
        } returns PageImpl(listOf(vehicle))

        every {
            vehicleService.getCurrentStatus(vehicle.id)
        } returns VehicleStatus.AVAILABLE

        val result = vehicleService.getAllVehicles(null, null, null, null, pageable)
        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(vehicleDTO, result.first())
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllVehicles returns multiple vehicles`() {
        val pageable = PageRequest.of(0, 10)
        val vehicle2 = Vehicle(
            id = 2L,
            licensePlate = "XYZ987",
            vin = "2HGCM82633A123456",
            kilometersTravelled = vehicle.kilometersTravelled,
            remainingFuel = vehicle.remainingFuel,
            totalFuel = vehicle.totalFuel,
            model = vehicle.model
        )

        every {
            vehicleRepository.findAll(null, null, null, Pageable.unpaged())
        } returns PageImpl(listOf(vehicle, vehicle2))

        every {
            vehicleService.getCurrentStatus(vehicle.id)
        } returns VehicleStatus.AVAILABLE

        val result = vehicleService.getAllVehicles(null, null, null, null, pageable)
        Assertions.assertEquals(2, result.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllVehicles returns empty page when no vehicles are found`() {
        val pageable = PageRequest.of(0, 10)
        every {
            vehicleRepository.findAll(null, null, null, Pageable.unpaged())
        } returns PageImpl(emptyList())

        every {
            vehicleService.getCurrentStatus(vehicle.id)
        } returns VehicleStatus.AVAILABLE

        val result = vehicleService.getAllVehicles(null, null, null, null, pageable)
        Assertions.assertTrue(result.isEmpty)
        Assertions.assertEquals(0, result.totalElements)
    }





    /*****************************
        GET VEHICLE BY ID TESTS
     ******************************/

    @Test
    @Transactional
    @Rollback
    open fun `getVehicleById returns vehicleDTO`() {
        every { vehicleRepository.findById(1L) } returns Optional.of(vehicle)

        val result = vehicleService.getVehicleById(1L)

        Assertions.assertEquals(vehicleDTO, result)
        verify(exactly = 1) { vehicleRepository.findById(1L) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `getVehicleById throws VehicleNotFoundException`() {
        every { vehicleRepository.findById(1L) } returns Optional.empty()
        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            vehicleService.getVehicleById(1L)
        }
    }




    /*****************************
        ADD VEHICLE TESTS
     ******************************/

    @Test
    @Transactional
    @Rollback
    open fun `addVehicle saves and returns vehicleDTO`() {
        mockVehicleSaveSuccess()
        val result = vehicleService.addVehicle(vehicleDTO)
        Assertions.assertEquals(vehicleDTO, result)
    }

    @Test
    @Transactional
    @Rollback
    open fun `addVehicle throws LicensePlateAlreadyExistsException`() {
        every { vehicleRepository.existsByLicensePlate(vehicleDTO.licensePlate) } returns true
        Assertions.assertThrows(LicensePlateAlreadyExistsException::class.java) {
            vehicleService.addVehicle(vehicleDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `addVehicle throws VinAlreadyExistsException`() {
        every { vehicleRepository.existsByLicensePlate(any()) } returns false
        every { vehicleRepository.existsByVin(vehicleDTO.vin) } returns true
        Assertions.assertThrows(VinAlreadyExistsException::class.java) {
            vehicleService.addVehicle(vehicleDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `addVehicle handles zero values correctly`() {
        val edgeDTO = vehicleDTO.copy(kilometersTravelled = 0, remainingFuel = 0.0, totalFuel = 0.0)
        val edgeVehicle = Vehicle(
            id = vehicle.id,
            licensePlate = vehicle.licensePlate,
            vin = vehicle.vin,
            kilometersTravelled = 0,
            remainingFuel = 0.0,
            totalFuel = 0.0,
            model = vehicle.model
        )

        every { vehicleRepository.existsByLicensePlate(any()) } returns false
        every { vehicleRepository.existsByVin(any()) } returns false
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)
        every { vehicleRepository.save(any()) } returns edgeVehicle

        val result = vehicleService.addVehicle(edgeDTO)
        Assertions.assertEquals(edgeDTO.kilometersTravelled, result.kilometersTravelled)
        Assertions.assertEquals(edgeDTO.remainingFuel, result.remainingFuel)
        Assertions.assertEquals(edgeDTO.totalFuel, result.totalFuel)
    }

    @Test
    @Transactional
    @Rollback
    open fun `addVehicle calls save on repository`() {
        mockVehicleSaveSuccess()
        vehicleService.addVehicle(vehicleDTO)
        verify(exactly = 1) { vehicleRepository.save(any()) }
    }



    /*****************************
        UPDATE VEHICLE TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `updateVehicleById updates vehicle fields`() {
        every { vehicleRepository.findById(1L) } returns Optional.of(vehicle)
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)
        every { vehicleRepository.existsByLicensePlate(vehicleDTO.licensePlate) } returns false
        every { vehicleRepository.existsByVin(vehicleDTO.vin) } returns false
        every { vehicleRepository.save(any()) } returns vehicle

        val result = vehicleService.updateVehicleById(1L, vehicleDTO)
        Assertions.assertEquals(vehicleDTO, result)
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateVehicleById updates fields correctly`() {
        val updatedDTO = vehicleDTO.copy(licensePlate = "NEW123", vin = "NEWVIN12345678901")
        val updatedVehicle = Vehicle(
            id = vehicle.id,
            licensePlate = "NEW123",
            vin = "NEWVIN12345678901",
            kilometersTravelled = vehicle.kilometersTravelled,
            remainingFuel = vehicle.remainingFuel,
            totalFuel = vehicle.totalFuel,
            model = vehicle.model
        )

        every { vehicleRepository.findById(1L) } returns Optional.of(vehicle)
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)
        every { vehicleRepository.existsByLicensePlate("NEW123") } returns false
        every { vehicleRepository.existsByVin("NEWVIN12345678901") } returns false
        every { vehicleRepository.save(any()) } returns updatedVehicle

        val result = vehicleService.updateVehicleById(1L, updatedDTO)
        Assertions.assertEquals("NEW123", result!!.licensePlate)
        Assertions.assertEquals("NEWVIN12345678901", result.vin)
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateVehicleById throws VehicleNotFoundException`() {
        every { vehicleRepository.findById(1L) } returns Optional.empty()
        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            vehicleService.updateVehicleById(1L, vehicleDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateVehicleById throws LicensePlateAlreadyExistsException when new plate exists`() {
        val updatedDTO = vehicleDTO.copy(licensePlate = "NEWPLATE")
        every { vehicleRepository.findById(1L) } returns Optional.of(vehicle)
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)
        every { vehicleRepository.existsByLicensePlate("NEWPLATE") } returns true

        Assertions.assertThrows(LicensePlateAlreadyExistsException::class.java) {
            vehicleService.updateVehicleById(1L, updatedDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateVehicleById throws VinAlreadyExistsException when new VIN exists`() {
        val updatedDTO = vehicleDTO.copy(vin = "NEWVIN12345678901")
        every { vehicleRepository.findById(1L) } returns Optional.of(vehicle)
        every { carModelRepository.findById(1L) } returns Optional.of(carModel)
        every { vehicleRepository.existsByLicensePlate(updatedDTO.licensePlate) } returns false
        every { vehicleRepository.existsByVin("NEWVIN12345678901") } returns true

        Assertions.assertThrows(VinAlreadyExistsException::class.java) {
            vehicleService.updateVehicleById(1L, updatedDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateVehicleById updates only provided fields`() {
    val partialUpdateDTO = vehicleDTO.copy(remainingFuel = 75.0)

    every { vehicleRepository.findById(1L) } returns Optional.of(vehicle)
    every { carModelRepository.findById(1L) } returns Optional.of(carModel)
    every { vehicleRepository.save(any()) } returns Vehicle(
        id = vehicle.id,
        licensePlate = vehicle.licensePlate,
        vin = vehicle.vin,
        kilometersTravelled = vehicle.kilometersTravelled,
        remainingFuel = 75.0,
        totalFuel = vehicle.totalFuel,
        model = vehicle.model
    )

    val result = vehicleService.updateVehicleById(1L, partialUpdateDTO)
        Assertions.assertEquals(75.0, result!!.remainingFuel)
        Assertions.assertEquals(vehicleDTO.kilometersTravelled, result.kilometersTravelled)
}




    /*****************************
    DELETE VEHICLES TESTS
     ******************************/

    @Test
    @Transactional
    @Rollback
    open fun `deleteVehicleById deletes if exists`() {
        every { vehicleRepository.existsById(1L) } returns true
        every { vehicleRepository.deleteById(1L) } just Runs
        vehicleService.deleteVehicleById(1L)
        verify { vehicleRepository.deleteById(1L) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `deleteVehicleById throws VehicleNotFoundException`() {
        every { vehicleRepository.existsById(1L) } returns false
        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            vehicleService.deleteVehicleById(1L)
        }
    }



    /*****************************
        FIND AVAILABLE VEHICLES TESTS
     ******************************/

    @Test
    @Transactional
    @Rollback
    open fun `findAvailableVehicles returns available vehicles`() {
        val pageable = PageRequest.of(0, 5)
        val start = LocalDateTime.of(2025, 4, 1, 0, 0)
        val end = LocalDateTime.of(2025, 4, 30, 23, 59)
        every {
            vehicleRepository.findAvailableVehicles(start, end, pageable)
        } returns PageImpl(listOf(vehicle))

        val result = vehicleService.findAvailableVehicles(start, end, pageable)
        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(vehicleDTO, result.first())
    }






    /*****************************
        DTO CONVERSION TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `vehicle toDTO and back toEntity should preserve data`() {
        val dto = vehicle.toDTO()
        every { carModelRepository.findById(dto.model.id!!) } returns Optional.of(carModel)
        val entity = dto.toEntity(carModelRepository)

        Assertions.assertEquals(vehicle.licensePlate, entity.licensePlate)
        Assertions.assertEquals(vehicle.vin, entity.vin)
        Assertions.assertEquals(vehicle.kilometersTravelled, entity.kilometersTravelled)
        Assertions.assertEquals(vehicle.remainingFuel, entity.remainingFuel)
        Assertions.assertEquals(vehicle.totalFuel, entity.totalFuel)
        Assertions.assertEquals(vehicle.model, entity.model)
    }
}