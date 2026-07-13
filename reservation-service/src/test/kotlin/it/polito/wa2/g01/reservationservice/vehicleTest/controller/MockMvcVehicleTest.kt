package it.polito.wa2.g01.reservationservice.vehicleTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.CarModelService
import it.polito.wa2.g01.reservationservice.services.VehicleService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springdoc.core.service.RequestBodyService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class MockMvcVehicleTest : IntegrationTest() {

    @Autowired
    private lateinit var body: RequestBodyService

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var carModelService: CarModelService

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @BeforeEach
    fun cleanBefore() {
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }

    @Test
    @Transactional
    @Rollback
    fun `get list of vehicles`() {
        mockMvc.get("/api/v1/vehicles/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                MockMvcResultMatchers.jsonPath("$.content").isArray()
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `invalid request - negative kilometersTravelled`() {
        mockMvc.get("/api/v1/vehicles?kilometersTravelled=-10") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `invalid request - negative remainingFuel`() {
        mockMvc.get("/api/v1/vehicles?remainingFuel=-5") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `invalid request - negative totalFuel`() {
        mockMvc.get("/api/v1/vehicles?totalFuel=-5") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `invalid request - negative page`() {
        mockMvc.get("/api/v1/vehicles?page=-1") {
            accept = MediaType.APPLICATION_JSON
        }
            .andExpect {
                status { is4xxClientError() }
            }
    }

    @Test
    @Transactional
    @Rollback
    fun `invalid request - size zero`() {
        mockMvc.get("/api/v1/vehicles?size=0") {
            accept = MediaType.APPLICATION_JSON
        }
            .andExpect {
                status { is4xxClientError() }
            }
    }

    @Test
    @Transactional
    @Rollback
    fun `get vehicle by id - vehicle found`() {
        val model = CarModelDTO(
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

        val dto = VehicleDTO(
            licensePlate = "TEST123",
            vin = "1HGCM82633A004352",
            kilometersTravelled = 1000,
            remainingFuel = 40.0,
            totalFuel = 50.0,
            model = carModelService.createModel(model)
        )

        val saved = vehicleService.addVehicle(dto)

        val vehicleId = saved.id
        mockMvc.get("/api/v1/vehicles/$vehicleId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
            MockMvcResultMatchers.jsonPath("$.content.size()").value(1)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `get vehicle by id - vehicle not found`() {
        val vehicleId = 999L
        mockMvc.get("/api/v1/vehicles/$vehicleId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `add vehicle - valid request`() {

        val model = CarModelDTO(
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

        val vehicle = VehicleDTO(
            id = null,
            kilometersTravelled = 100,
            remainingFuel = 50.0,
            totalFuel = 60.0,
            licensePlate = "AA123BB",
            vin = "1HGCM82633A004352",
            model = carModelService.createModel(model)
        )

        mockMvc.post("/api/v1/vehicles/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicle)
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
            jsonPath("$.licensePlate") { value("AA123BB") }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `add vehicle - invalid negative kilometersTravelled`() {
        val vehicle = VehicleDTO(
            id = null,
            kilometersTravelled = -5, //not valid
            remainingFuel = 50.0,
            totalFuel = 60.0,
            licensePlate = "AA123BB",
            vin = "1HGCM82633A004352",
            model = carModelService.createModel(
                CarModelDTO(
                id = 1,
                brand = "FIAT",
                model = "Punto",
                modelYear = 2015,
                description = "Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.",
                image = "car-1.jpg",
                segment = "compact",
                doorNumber = 4,
                seatingCapacity = 5,
                luggageCapacity = 3,
                category = "economic",
                engineType = EngineType.Petrol,
                transmissionType = TransmissionType.Manual,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1600,
                airConditioning = true,
                infotainmentOptions = "Radio,USB",
                safetyFeatures = "airbag",
                dailyPrice = 23.0
            ))
        )

        mockMvc.post("/api/v1/vehicles/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicle)
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `add vehicle - invalid blank license plate`() {
        val vehicle = VehicleDTO(
            id = null,
            kilometersTravelled = 0,
            remainingFuel = 50.0,
            totalFuel = 60.0,
            licensePlate = "", //empty
            vin = "1HGCA82633A004352",
            model = carModelService.createModel(CarModelDTO(
                id = 1,
                brand = "FIAT",
                model = "Punto",
                modelYear = 2015,
                description = "Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.",
                image = "car-1.jpg",
                segment = "compact",
                doorNumber = 4,
                seatingCapacity = 5,
                luggageCapacity = 3,
                category = "economic",
                engineType = EngineType.Petrol,
                transmissionType = TransmissionType.Manual,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1600,
                airConditioning = true,
                infotainmentOptions = "Radio,USB",
                safetyFeatures = "airbag",
                dailyPrice = 23.0
            ))
        )

        mockMvc.post("/api/v1/vehicles/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicle)
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `update vehicle - valid request`() {

        val model = CarModelDTO(
            id = 1,
            brand = "FIAT",
            model = "Punto",
            modelYear = 2015,
            description = "Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.",
            image = "car-1.jpg",
            segment = "compact",
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 3,
            category = "economic",
            engineType = EngineType.Petrol,
            transmissionType = TransmissionType.Manual,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1600,
            airConditioning = true,
            infotainmentOptions = "Radio,USB",
            safetyFeatures = "airbag",
            dailyPrice = 23.0
        )

        val modelCreated = carModelService.createModel(model)

        val vehicleCreated = VehicleDTO(
            kilometersTravelled = 100,
            remainingFuel = 50.0,
            totalFuel = 60.0,
            licensePlate = "AA123BB",
            vin = "1HGCM82633A004352",
            model = modelCreated
        )

        val response1 = mockMvc.post("/api/v1/vehicles/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicleCreated)
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
            jsonPath("$.licensePlate") { value("AA123BB") }
        }.andReturn()

        val responseBody = response1.response.contentAsString
        val createdVehicle = objectMapper.readValue(responseBody, VehicleDTO::class.java)
        val createdId = createdVehicle.id

        //update
        val vehicle = VehicleDTO(
            kilometersTravelled = 400, //change
            remainingFuel = 40.0,
            totalFuel = 50.0,
            licensePlate = "BB456CC",
            vin = "1HGCM82633A004353",
            model = modelCreated
        )

        mockMvc.put("/api/v1/vehicles/${createdId}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicle)
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `update vehicle - vehicle not found`() {
        val vehicle = VehicleDTO(
            id = null,
            kilometersTravelled = 200,
            remainingFuel = 40.0,
            totalFuel = 50.0,
            licensePlate = "BB456CC",
            vin = "1HGCM82633A004353",
            model = carModelService.createModel(CarModelDTO(
                id = 1,
                brand = "FIAT",
                model = "Punto",
                modelYear = 2015,
                description = "Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.",
                image = "car-1.jpg",
                segment = "compact",
                doorNumber = 4,
                seatingCapacity = 5,
                luggageCapacity = 3,
                category = "economic",
                engineType = EngineType.Petrol,
                transmissionType = TransmissionType.Manual,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1600,
                airConditioning = true,
                infotainmentOptions = "Radio,USB",
                safetyFeatures = "airbag",
                dailyPrice = 23.0
            ))
        )

        mockMvc.put("/api/v1/vehicles/9999") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicle)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `update vehicle - invalid negative totalFuel`() {
        val vehicle = VehicleDTO(
            id = null,
            kilometersTravelled = 200,
            remainingFuel = 40.0,
            totalFuel = -10.0, //not valid
            licensePlate = "BB456CC",
            vin = "1HGCM82633A004353",
            model = carModelService.createModel(CarModelDTO(
                id = 1,
                brand = "FIAT",
                model = "Punto",
                modelYear = 2015,
                description = "Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.",
                image = "car-1.jpg",
                segment = "compact",
                doorNumber = 4,
                seatingCapacity = 5,
                luggageCapacity = 3,
                category = "economic",
                engineType = EngineType.Petrol,
                transmissionType = TransmissionType.Manual,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1600,
                airConditioning = true,
                infotainmentOptions = "Radio,USB",
                safetyFeatures = "airbag",
                dailyPrice = 23.0
            ))
        )

        mockMvc.put("/api/v1/vehicles/1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicle)
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `delete vehicle - valid request`() {
        val model = CarModelDTO(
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

        val dto = VehicleDTO(
            licensePlate = "TEST123",
            vin = "1HGCM82633A004352",
            kilometersTravelled = 1000,
            remainingFuel = 40.0,
            totalFuel = 50.0,
            model = carModelService.createModel(model)
        )

        val saved = vehicleService.addVehicle(dto)

        val vehicleId = saved.id
        mockMvc.delete("/api/v1/vehicles/$vehicleId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `delete vehicle - vehicle not found`() {
        mockMvc.delete("/api/v1/vehicles/9999") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `find available vehicles - valid`() {
        val from = LocalDateTime.now().plusDays(1)
        val to = LocalDateTime.now().plusDays(2)

        mockMvc.get("/api/v1/vehicles/available-vehicles?from=$from&to=$to") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `find available vehicles - from after to`() {
        val from = LocalDateTime.now().plusDays(3)
        val to = LocalDateTime.now().plusDays(2)

        mockMvc.get("/api/v1/vehicles/available-vehicles?from=$from&to=$to") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `find available vehicles - dates in the past`() {
        val from = LocalDateTime.now().minusDays(2)
        val to = LocalDateTime.now().plusDays(1)

        mockMvc.get("/api/v1/vehicles/available-vehicles?from=$from&to=$to") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `find available vehicles - negative page`() {
        val from = LocalDateTime.now().plusDays(1)
        val to = LocalDateTime.now().plusDays(2)

        mockMvc.get("/api/v1/vehicles/available-vehicles?from=$from&to=$to&page=-1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `find available vehicles - size zero`() {
        val from = LocalDateTime.now().plusDays(1)
        val to = LocalDateTime.now().plusDays(2)

        mockMvc.get("/api/v1/vehicles/available-vehicles?from=$from&to=$to&size=0") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }
}