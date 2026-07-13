package it.polito.wa2.g01.reservationservice.maintenanceTest.service

import io.mockk.every
import io.mockk.mockk
import it.polito.wa2.g01.reservationservice.controllers.MaintenanceNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.MaintenanceDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.Maintenance
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.repositories.MaintenanceRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.MaintenanceServiceImpl
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.domain.Specification
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.Optional

open class MaintenanceServiceImplTest {

    private lateinit var maintenanceRepository: MaintenanceRepository
    private lateinit var vehicleRepository: VehicleRepository
    private lateinit var maintenanceService: MaintenanceServiceImpl

    private lateinit var vehicle: Vehicle
    private lateinit var maintenance: Maintenance
    private lateinit var maintenanceDTO: MaintenanceDTO

    @BeforeEach
    fun setup() {
        maintenanceRepository = mockk()
        vehicleRepository = mockk()
        maintenanceService = MaintenanceServiceImpl(maintenanceRepository, vehicleRepository)

        // Vehicle setup
        vehicle = Vehicle(
            id = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = CarModel(
                id = 1L,
                brand = "Tesla",
                model = "Model S",
                modelYear = 2023,
                description = "Electric luxury sedan",
                image = "",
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
        )

        // Maintenance setup
        maintenance = Maintenance(
            id = 1L,
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.of(2025, 4, 1),
            endDate = LocalDate.of(2025, 4, 10),
            description = "Routine maintenance",
            vehicle = vehicle
        )

        maintenanceDTO = maintenance.toDTO()
    }



    /*****************************
    GET MAINTENANCE TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getAllMaintenances returns paginated maintenance list`() {
        val pageable = PageRequest.of(0, 10)
        every {
            maintenanceRepository.findAll(any<Specification<Maintenance>>(), eq(pageable))
        } returns PageImpl(listOf(maintenance))

        val result = maintenanceService.getAllMaintenances(vehicle.id, null, null, null, pageable)
        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(maintenanceDTO, result.first())
    }

    @Test
    @Transactional
    @Rollback
    open fun `getMaintenanceById returns maintenanceDTO`() {
        every { vehicleRepository.existsById(vehicle.id) } returns true
        every { maintenanceRepository.findById(1L) } returns Optional.of(maintenance)

        val result = maintenanceService.getMaintenanceById(vehicle.id, 1L)
        Assertions.assertEquals(maintenanceDTO, result)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getMaintenanceById throws MaintenanceNotFoundException`() {
        every { vehicleRepository.existsById(vehicle.id) } returns true
        every { maintenanceRepository.findById(1L) } returns Optional.empty()

        Assertions.assertThrows(MaintenanceNotFoundException::class.java) {
            maintenanceService.getMaintenanceById(vehicle.id, 1L)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `getMaintenanceById throws VehicleNotFoundException`() {
        every { vehicleRepository.existsById(vehicle.id) } returns false

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            maintenanceService.getMaintenanceById(vehicle.id, 1L)
        }
    }




    /*****************************
    CREATE MAINTENANCE TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `createMaintenance creates and returns maintenanceDTO`() {
        every { vehicleRepository.findById(vehicle.id) } returns Optional.of(vehicle)
        every { maintenanceRepository.save(any()) } returns maintenance

        val result = maintenanceService.createMaintenance(vehicle.id, maintenanceDTO)
        Assertions.assertEquals(maintenanceDTO, result)
    }

    @Test
    @Transactional
    @Rollback
    open fun `createMaintenance throws VehicleNotFoundException`() {
        every { vehicleRepository.findById(vehicle.id) } returns Optional.empty()

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            maintenanceService.createMaintenance(vehicle.id, maintenanceDTO)
        }
    }




    /*****************************
    UPDATE MAINTENANCE TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `updateMaintenance updates and returns maintenanceDTO`() {
        every { vehicleRepository.existsById(vehicle.id) } returns true
        every { maintenanceRepository.findById(1L) } returns Optional.of(maintenance)
        every { maintenanceRepository.save(any()) } returns maintenance

        val updatedDTO = maintenanceDTO.copy(status = MaintenanceStatus.COMPLETED)
        val result = maintenanceService.updateMaintenance(vehicle.id, 1L, updatedDTO)
        Assertions.assertEquals(updatedDTO, result)
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateMaintenance throws VehicleNotFoundException`() {
        every { vehicleRepository.existsById(vehicle.id) } returns false

        val updatedDTO = maintenanceDTO.copy(status = MaintenanceStatus.COMPLETED)

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            maintenanceService.updateMaintenance(vehicle.id, 1L, updatedDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateMaintenance throws MaintenanceNotFoundException`() {
        every { vehicleRepository.existsById(vehicle.id) } returns true
        every { maintenanceRepository.findById(1L) } returns Optional.empty()

        val updatedDTO = maintenanceDTO.copy(status = MaintenanceStatus.COMPLETED)

        Assertions.assertThrows(MaintenanceNotFoundException::class.java) {
            maintenanceService.updateMaintenance(vehicle.id, 1L, updatedDTO)
        }
    }
}