package it.polito.wa2.g01.reservationservice.vehicleTest.service

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.entities.VehicleStatus
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.VehicleService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
@Transactional
@Rollback
class VehicleServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    private lateinit var savedModel: CarModel
    private lateinit var savedModel2: CarModel
    private lateinit var savedModel3: CarModel


    @BeforeEach
    fun setup() {
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()


        val model1 = CarModel(
            brand = "Ferrari",
            model = "Model 5",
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
        savedModel = carModelRepository.save(model1)

        val model2= CarModel(
            brand = "Lamborghini",
            model = "Vortex X",
            modelYear = 2023,
            description = "Electric Coupe",
            image = "",
            segment = "C",
            doorNumber = 2,
            seatingCapacity = 4,
            luggageCapacity = 380,
            category = "Premium",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 600,
            airConditioning = true,
            infotainmentOptions = "Touchscreen, Bluetooth, Apple CarPlay",
            safetyFeatures = "Autopilot, ABS, Lane Assist",
            dailyPrice = 120.0
        )
        savedModel2 = carModelRepository.save(model2)

        val model3= CarModel(
            brand = "Maserati",
            model = "Electra GT",
            modelYear = 2024,
            description = "Electric SUV",
            image = "",
            segment = "E",
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 500,
            category = "Luxury",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 700,
            airConditioning = true,
            infotainmentOptions = "Touchscreen, Bluetooth, Apple CarPlay, Android Auto",
            safetyFeatures = "Autopilot, ABS, Lane Assist, 360° Camera",
            dailyPrice = 150.0
        )
        savedModel3 = carModelRepository.save(model3)

        vehicleRepository.saveAll(
            listOf(
                Vehicle(
                    licensePlate = "VEHICLE1",
                    vin = "5YJSA1E26FF101WWW",
                    kilometersTravelled = 15000,
                    remainingFuel = 100.0,
                    totalFuel = 100.0,
                    model = savedModel
                ),
                Vehicle(
                    licensePlate = "MAINT123",
                    vin = "5YJSA1E26FF101XXX",
                    kilometersTravelled = 15000,
                    remainingFuel = 100.0,
                    totalFuel = 100.0,
                    model = savedModel2
                ),
                Vehicle(
                    licensePlate = "HHHHHHH",
                    vin = "5YJSA1E26FF101HHH",
                    kilometersTravelled = 10000,
                    remainingFuel = 100.0,
                    totalFuel = 100.0,
                    model = savedModel3
                )
            )
        )
    }






    @Test
    @Transactional
    @Rollback
    fun `add a vehicle successfully`() {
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

        val dto = VehicleDTO(
            licensePlate = "TEST123",
            vin = "1HGCM82633A004352",
            kilometersTravelled = 1000,
            remainingFuel = 40.0,
            totalFuel = 50.0,
            model = savedModel.toDTO()
        )

        val saved = vehicleService.addVehicle(dto)

        Assertions.assertNotNull(saved.id)
        Assertions.assertEquals("TEST123", saved.licensePlate)
        Assertions.assertEquals("1HGCM82633A004352", saved.vin)
    }


    @Test
    @Transactional
    @Rollback
    fun `update an existing vehicle`() {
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

        val dto = VehicleDTO(
            licensePlate = "TEST123",
            vin = "1HGCM82633A004352",
            kilometersTravelled = 1000,
            remainingFuel = 40.0,
            totalFuel = 50.0,
            model = savedModel.toDTO()
        )

        val saved = vehicleService.addVehicle(dto)

        val updatedDTO = dto.copy(
            licensePlate = "UPDATED123",
            vin = "1HGCM82633A004359",
            kilometersTravelled = 3000,
            remainingFuel = 20.0
        )

        val updated = vehicleService.updateVehicleById(saved.id!!, updatedDTO)
        Assertions.assertEquals("UPDATED123", updated!!.licensePlate)
        Assertions.assertEquals(3000, updated.kilometersTravelled)
        Assertions.assertEquals("1HGCM82633A004359", updated.vin)
    }

    @Test
    @Transactional
    @Rollback
    fun `delete a vehicle`() {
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

        val dto = VehicleDTO(
            licensePlate = "TEST123",
            vin = "1HGCM82633A004352",
            kilometersTravelled = 1000,
            remainingFuel = 40.0,
            totalFuel = 50.0,
            model = savedModel.toDTO()
        )

        val saved = vehicleService.addVehicle(dto)

        vehicleService.deleteVehicleById(saved.id!!)

        val ex = assertThrows<Exception> {
            vehicleService.getVehicleById(saved.id!!)
        }

        Assertions.assertTrue(ex is VehicleNotFoundException)
    }

    @Test
    @Transactional
    @Rollback
    fun `get a vehicle by ID`() {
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

        val dto = VehicleDTO(
            licensePlate = "GET123",
            vin = "1HGCM82633A004356",
            kilometersTravelled = 500,
            remainingFuel = 45.0,
            totalFuel = 50.0,
            model = savedModel.toDTO()
        )

        val saved = vehicleService.addVehicle(dto)
        val fetched = vehicleService.getVehicleById(saved.id!!)

        Assertions.assertEquals("GET123", fetched.licensePlate)
    }

    @Test
    @Transactional
    @Rollback
    fun `find available vehicles in a time range`() {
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

        val dto = VehicleDTO(
            licensePlate = "AVAIL123",
            vin = "1HGCM82633A004357",
            kilometersTravelled = 0,
            remainingFuel = 50.0,
            totalFuel = 50.0,
            model = savedModel.toDTO()
        )

        vehicleService.addVehicle(dto)

        val now = LocalDateTime.now()
        val result = vehicleService.findAvailableVehicles(
            now.minusDays(1),
            now.plusDays(1),
            PageRequest.of(0, 10)
        )

        Assertions.assertTrue(result.content.any { it.licensePlate == "AVAIL123" })
    }


    @Test
    @Transactional
    @Rollback
    fun `getAllVehicles with only availability returns all matching`() {
        val page = vehicleService.getAllVehicles(
            availability = VehicleStatus.AVAILABLE,
            kilometersTravelled = null,
            remainingFuel = null,
            totalFuel = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(3, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllVehicles with full match on all filters`() {
        val page = vehicleService.getAllVehicles(
            availability = VehicleStatus.AVAILABLE,
            kilometersTravelled = 15000,
            remainingFuel = 30.0,
            totalFuel = 40.0,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(0, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllVehicles with no match returns empty page`() {
        val page = vehicleService.getAllVehicles(
            availability = VehicleStatus.AVAILABLE,
            kilometersTravelled = 9999,
            remainingFuel = 1.0,
            totalFuel = 10.0,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(0, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllVehicles pagination works correctly`() {
        val page = vehicleService.getAllVehicles(
            availability = null,
            kilometersTravelled = null,
            remainingFuel = null,
            totalFuel = null,
            pageable = PageRequest.of(0, 1)
        )

        Assertions.assertEquals(1, page.content.size)
        Assertions.assertEquals(3, page.totalElements)
    }

}