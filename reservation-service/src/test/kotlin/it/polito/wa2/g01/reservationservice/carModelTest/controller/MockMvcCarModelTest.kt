package it.polito.wa2.g01.reservationservice.carModelTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.services.CarModelService
import org.junit.jupiter.api.Test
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

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
class MockMvcCarModelTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var carModelService: CarModelService

    val carModel = CarModelDTO(
        id = null,
        brand = "Tesla",
        model = "Model 5",
        modelYear = 2023,
        description = "Electric car with cutting-edge technology.",
        image = "tesla-model3.jpg",
        segment = "sedan",
        doorNumber = 4,
        seatingCapacity = 5,
        luggageCapacity = 2,
        category = "premium",
        engineType = EngineType.Electric,
        transmissionType = TransmissionType.Automatic,
        drivetrain = Drivetrain.RWD,
        motorDisplacement = 0,
        airConditioning = true,
        infotainmentOptions = "Bluetooth,Navigation",
        safetyFeatures = "Airbags,Autopilot",
        dailyPrice = 70.0
    )

    @Test
    @Transactional
    @Rollback
    fun `get all car models`() {
        mockMvc.get("/api/v1/models/") {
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
    fun `get car models filtered by brand`() {
        mockMvc.get("/api/v1/models/") {
            param("brand", "Toyota")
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
    fun `invalid request - negative page`() {
        mockMvc.get("/api/v1/models?page=-1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `invalid request - size zero`() {
        mockMvc.get("/api/v1/models?size=0") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `get car model by id - model found`() {
        val c1 = carModelService.createModel(carModel)
        val carModelId = c1.id
        mockMvc.get("/api/v1/models/$carModelId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.id").value(1)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `get car model by id - model not found`() {
        val carModelId = 999L
        mockMvc.get("/api/v1/models/$carModelId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `add car model - valid request`() {

        mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModel)
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
            jsonPath("$.brand") { value("Tesla") }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `add car model - invalid blank brand`() {
        val carModelC = CarModelDTO(
            id = null,
            brand = "", //empty
            model = "Model Y",
            modelYear = 2023,
            description = "Compact electric SUV.",
            image = "tesla-modely.jpg",
            segment = "SUV",
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 3,
            category = "premium",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Bluetooth,Navigation",
            safetyFeatures = "Airbags,Autopilot",
            dailyPrice = 75.0
        )

        mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModelC)
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `update car model - valid request`() {
        val c1 = carModelService.createModel(carModel)
        val carModelId = c1.id
        val carModelUp = CarModelDTO(
            id = null,
            brand = "Tesla",
            model = "Model S",
            modelYear = 2021,
            description = "Luxury electric sedan.",
            image = "tesla-models.jpg",
            segment = "sedan",
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 2,
            category = "luxury",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Bluetooth,Navigation",
            safetyFeatures = "Airbags,Autopilot",
            dailyPrice = 90.0
        )

        mockMvc.put("/api/v1/models/$carModelId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModelUp)
        }.andExpect {
            status { isOk() }
            jsonPath("$.model") { value("Model S") }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `update car model - model not found`() {
        val carModelId = 9999L
        val carModelUp = CarModelDTO(
            id = null,
            brand = "Tesla",
            model = "Model X",
            modelYear = 2020,
            description = "Electric SUV with falcon doors.",
            image = "tesla-modelx.jpg",
            segment = "SUV",
            doorNumber = 5,
            seatingCapacity = 7,
            luggageCapacity = 3,
            category = "luxury",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Bluetooth,Navigation",
            safetyFeatures = "Airbags,Autopilot",
            dailyPrice = 85.0
        )

        mockMvc.put("/api/v1/models/$carModelId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModelUp)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `update car model - invalid daily price`() {
        val c1 = carModelService.createModel(carModel)
        val carModelId = c1.id
        val carModelT = CarModelDTO(
            id = null,
            brand = "Tesla",
            model = "Roadster",
            modelYear = 2024,
            description = "Electric sports car.",
            image = "tesla-roadster.jpg",
            segment = "sports",
            doorNumber = 2,
            seatingCapacity = 2,
            luggageCapacity = 1,
            category = "luxury",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.RWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Bluetooth,Navigation",
            safetyFeatures = "Airbags,Autopilot",
            dailyPrice = -100.0 //negative
        )

        mockMvc.put("/api/v1/models/$carModelId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModelT)
        }.andExpect {
            status { is4xxClientError() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `delete existing car model`() {
        val c1 = carModelService.createModel(carModel)
        val carModelId = c1.id
        mockMvc.delete("/api/v1/models/$carModelId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            MockMvcResultMatchers.jsonPath("$.message").value("Car model deleted successfully")
        }
    }
}