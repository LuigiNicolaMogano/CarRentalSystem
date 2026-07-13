package it.polito.wa2.g01.reservationservice.maintenanceTest.service

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.controllers.MaintenanceNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.MaintenanceDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.Maintenance
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.MaintenanceRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.MaintenanceService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class MaintenanceServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var maintenanceService: MaintenanceService

    @Autowired
    private lateinit var maintenanceRepository: MaintenanceRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    private lateinit var vehicle: Vehicle
    private lateinit var savedModel: CarModel



    @BeforeEach
    fun setup() {
        maintenanceRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()

        val model = CarModel(
            brand = "Tesla",
            model = "Model 3",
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

        savedModel = carModelRepository.save(model)

        vehicle = vehicleRepository.save(
            Vehicle(
                licensePlate = "MAINT123",
                vin = "5YJSA1E26FF101XXX",
                kilometersTravelled = 15000,
                remainingFuel = 100.0,
                totalFuel = 100.0,
                model = savedModel
            )
        )

        maintenanceRepository.saveAll(
            listOf(
                Maintenance(
                    status = MaintenanceStatus.SCHEDULED,
                    startDate = LocalDate.of(2025, 5, 1),
                    endDate = LocalDate.of(2025, 5, 5),
                    description = "Scheduled check",
                    vehicle = vehicle
                ),
                Maintenance(
                    status = MaintenanceStatus.COMPLETED,
                    startDate = LocalDate.of(2025, 4, 20),
                    endDate = LocalDate.of(2025, 4, 25),
                    description = "Completed oil change",
                    vehicle = vehicle
                ),
                Maintenance(
                    status = MaintenanceStatus.IN_PROGRESS,
                    startDate = LocalDate.of(2025, 5, 10),
                    endDate = LocalDate.of(2025, 5, 15),
                    description = "Brake work",
                    vehicle = vehicle
                )
            )
        )
    }

    /************************************
      GET ALL MAINTENANCE TESTS
     *****************************/
    @Test
    @Transactional
    @Rollback
    fun `getAllMaintenances with only vehicleId returns all`() {
        val page = maintenanceService.getAllMaintenances(
            vehicleId = vehicle.id,
            startDate = null,
            endDate = null,
            status = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(3, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllMaintenances with status filter returns matching entries`() {
        val page = maintenanceService.getAllMaintenances(
            vehicleId = vehicle.id,
            startDate = null,
            endDate = null,
            status = "COMPLETED",
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(1, page.totalElements)
        Assertions.assertEquals(MaintenanceStatus.COMPLETED, page.content.first().status)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllMaintenances with date range filters`() {
        val page = maintenanceService.getAllMaintenances(
            vehicleId = vehicle.id,
            startDate = LocalDate.of(2025, 5, 1),
            endDate = LocalDate.of(2025, 5, 31),
            status = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(2, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllMaintenances with no match returns empty page`() {
        val page = maintenanceService.getAllMaintenances(
            vehicleId = vehicle.id,
            startDate = LocalDate.of(2030, 1, 1),
            endDate = LocalDate.of(2030, 1, 31),
            status = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(0, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllMaintenances pagination works`() {
        val page = maintenanceService.getAllMaintenances(
            vehicleId = vehicle.id,
            startDate = null,
            endDate = null,
            status = null,
            pageable = PageRequest.of(0, 2)
        )

        Assertions.assertEquals(2, page.content.size)
        Assertions.assertEquals(3, page.totalElements)
    }


    /************************************
      GET MAINTENANCE BY ID TESTS
     *****************************/

    @Test
    @Transactional
    @Rollback
    fun `getMaintenanceById returns maintenance for valid vehicle and maintenance`() {
        val target = maintenanceRepository.findAll().first()

        val dto = maintenanceService.getMaintenanceById(vehicle.id, target.id)

        Assertions.assertEquals(target.id, dto.id)
        Assertions.assertEquals(target.description, dto.description)
    }

    @Test
    @Transactional
    @Rollback
    fun `getMaintenanceById throws VehicleNotFoundException if vehicle does not exist`() {
        val nonExistentVehicleId = 9999L
        val maintenanceId = maintenanceRepository.findAll().first().id

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            maintenanceService.getMaintenanceById(nonExistentVehicleId, maintenanceId)
        }

    }

    @Test
    @Transactional
    @Rollback
    fun `getMaintenanceById throws MaintenanceNotFoundException if maintenance does not exist`() {
        val nonExistentMaintenanceId = 9999L

        Assertions.assertThrows(MaintenanceNotFoundException::class.java) {
            maintenanceService.getMaintenanceById(vehicle.id, nonExistentMaintenanceId)
        }

    }

    @Test
    @Transactional
    @Rollback
    fun `getMaintenanceById throws MaintenanceNotFoundException if maintenance is not linked to the given vehicle`() {
        val model2 = carModelRepository.save(
            CarModel(
                brand = "Toyota",
                model = "Corolla",
                modelYear = 2023,
                description = "Compact Sedan",
                image = "",
                segment = "C",
                doorNumber = 4,
                seatingCapacity = 5,
                luggageCapacity = 400,
                category = "Standard",
                engineType = EngineType.Electric,
                transmissionType = TransmissionType.Manual,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1800,
                airConditioning = true,
                infotainmentOptions = "Touchscreen, Bluetooth",
                safetyFeatures = "ABS, Airbags",
                dailyPrice = 50.0
            )
        )
        val otherVehicle = vehicleRepository.save(
            Vehicle(
                licensePlate = "OTH123",
                vin = "VINOTHER000",
                kilometersTravelled = 1000,
                remainingFuel = 50.0,
                totalFuel = 50.0,
                model = model2
            )
        )

        val otherMaintenance = maintenanceRepository.save(
            Maintenance(
                status = MaintenanceStatus.SCHEDULED,
                startDate = LocalDate.now(),
                endDate = LocalDate.now().plusDays(1),
                description = "Not this vehicle's maintenance",
                vehicle = otherVehicle
            )
        )

        Assertions.assertThrows(MaintenanceNotFoundException::class.java) {
            maintenanceService.getMaintenanceById(vehicle.id, otherMaintenance.id)
        }
    }



    /************************************
      CREATE MAINTENANCE TESTS
     *****************************/
    @Test
    @Transactional
    @Rollback
    fun `createMaintenance successfully creates a new record`() {
        val dto = MaintenanceDTO(
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.of(2025, 6, 1),
            endDate = LocalDate.of(2025, 6, 5),
            description = "Check brakes",
            vehicleId = vehicle.id
        )

        val result = maintenanceService.createMaintenance(vehicle.id, dto)

        Assertions.assertNotNull(result.id)
        Assertions.assertEquals(dto.status, result.status)
        Assertions.assertEquals(dto.startDate, result.startDate)
        Assertions.assertEquals(dto.endDate, result.endDate)
        Assertions.assertEquals(dto.description, result.description)
        Assertions.assertEquals(vehicle.id, result.vehicleId)

        Assertions.assertEquals(4, maintenanceRepository.count())
    }

    @Test
    @Transactional
    @Rollback
    fun `createMaintenance throws VehicleNotFoundException if vehicle does not exist`() {
        val dto = MaintenanceDTO(
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.of(2025, 6, 1),
            endDate = LocalDate.of(2025, 6, 5),
            description = "Test failure",
            vehicleId = 9999L
        )

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            maintenanceService.createMaintenance(9999L, dto)
        }
    }


    /************************************
      UPDATE MAINTENANCE TESTS
     *****************************/
    @Test
    @Transactional
    @Rollback
    fun `updateMaintenance updates an existing maintenance record`() {
        val existing = maintenanceRepository.findAll().first()

        val updatedDTO = MaintenanceDTO(
            status = MaintenanceStatus.COMPLETED,
            startDate = LocalDate.of(2025, 6, 1),
            endDate = LocalDate.of(2025, 6, 3),
            description = "Updated description",
            vehicleId = vehicle.id
        )

        val result = maintenanceService.updateMaintenance(vehicle.id, existing.id, updatedDTO)

        Assertions.assertEquals(existing.id, result.id)
        Assertions.assertEquals(updatedDTO.status, result.status)
        Assertions.assertEquals(updatedDTO.startDate, result.startDate)
        Assertions.assertEquals(updatedDTO.endDate, result.endDate)
        Assertions.assertEquals(updatedDTO.description, result.description)
    }

    @Test
    @Transactional
    @Rollback
    fun `updateMaintenance throws VehicleNotFoundException if vehicle does not exist`() {
        val existing = maintenanceRepository.findAll().first()

        val dto = MaintenanceDTO(
            status = MaintenanceStatus.COMPLETED,
            startDate = LocalDate.of(2025, 6, 1),
            endDate = LocalDate.of(2025, 6, 3),
            description = "Attempt update",
            vehicleId = 9999L
        )

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            maintenanceService.updateMaintenance(9999L, existing.id, dto)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `updateMaintenance throws MaintenanceNotFoundException if maintenance does not exist for vehicle`() {
        val nonExistentMaintenanceId = 9999L

        val dto = MaintenanceDTO(
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.of(2025, 6, 1),
            endDate = LocalDate.of(2025, 6, 3),
            description = "Non-existent maintenance",
            vehicleId = vehicle.id
        )

        Assertions.assertThrows(MaintenanceNotFoundException::class.java) {
            maintenanceService.updateMaintenance(vehicle.id, nonExistentMaintenanceId, dto)
        }
    }


}