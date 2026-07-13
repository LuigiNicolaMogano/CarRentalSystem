package it.polito.wa2.g01.reservationservice.carModelTest.controller

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.core.ParameterizedTypeReference
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateCarModelTest : IntegrationTest() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `get all car models with filters and sorting`() {
        val response = restTemplate.exchange(
            "/api/v1/models/?brand=Toyota&sort=model,desc",
            HttpMethod.GET,
            null,
            String::class.java
        )
        println("Response status code: ${response.statusCode}")
        println("Raw JSON: ${response.body}")
        assert(response.statusCode == HttpStatus.OK)
        val objectMapper = jacksonObjectMapper()
        val jsonNode = objectMapper.readTree(response.body)
        val content = jsonNode["content"]
        assert(content.all { it["brand"].asText() == "Toyota" })
    }

    @Test
    fun `get all models paginated`() {

        val response = restTemplate.exchange(
            "/api/v1/models/?page=0&size=10",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Response status code: ${response.statusCode}")
        println("Raw JSON: ${response.body}")
        assert(response.statusCode == HttpStatus.OK)
        val objectMapper = jacksonObjectMapper()
        val jsonNode = objectMapper.readTree(response.body)

        val content = jsonNode["content"]
        val pageNode = jsonNode["page"]
        val size = pageNode?.get("size")?.asInt() ?: -1

        println("Content size: ${content.size()}")
        assert(size <= 10)
    }

    @Test
    fun `invalid request - negative page`() {
        val response = restTemplate.exchange(
            "/api/v1/models/?page=-1",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Response status code: ${response.statusCode}")
        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body?.contains("\"title\":\"Invalid request parameter\"") == true)
        assert(response.body?.contains("\"detail\":\"Page index must be non-negative\"") == true)
    }

    @Test
    fun `invalid request - size zero`() {
        val response = restTemplate.exchange(
            "/api/v1/models/?size=0",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Response status code: ${response.statusCode}")
        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body?.contains("\"title\":\"Invalid request parameter\"") == true)
        assert(response.body?.contains("\"detail\":\"Page size must be greater than zero\"") == true)
    }

    @Test
    fun `get model by id - not found`() {
        val carModelId = 9999L
        val response = restTemplate.getForEntity(
            "/api/v1/models/$carModelId",
            String::class.java
        )

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `get model by id`() {
        val carModelId = 2L

        val getResponse = restTemplate.getForEntity(
            "/api/v1/models/$carModelId",
            CarModelDTO::class.java
        )

        assert(getResponse.statusCode == HttpStatus.OK)
    }

    @Test
    fun `create car model`() {
        val dto = CarModelDTO(
            id = null,
            model = "Yaris",
            brand = "Toyota",
            description = "City car",
            category = "City",
            segment = "B",
            modelYear = 2023,
            motorDisplacement = 1500,
            engineType = EngineType.Hybrid,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.FWD,
            dailyPrice = 49.99,
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 300,
            infotainmentOptions = "Apple CarPlay",
            safetyFeatures = "ABS, Airbags",
            airConditioning = true
        )


        val postResponse = restTemplate.postForEntity(
            "/api/v1/models/",
            dto,
            CarModelDTO::class.java
        )

        println("Response body: ${postResponse.body}")
        assert(postResponse.statusCode == HttpStatus.CREATED)

        val created = postResponse.body!!
        assert(created.id != null)
        assert(created.brand == "Toyota")
    }

    @Test
    fun `create a car model with invalid fields`() {
        val invalidModel = CarModelDTO(
            id = null,
            brand = "", // Empty brand
            model = "Test",
            modelYear = 3000, // out of range
            dailyPrice = -10.0, // Negative
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 100,
            motorDisplacement = 1600,
            drivetrain = Drivetrain.FWD,
            engineType = EngineType.Petrol,
            transmissionType = TransmissionType.Manual,
            airConditioning = true,
            infotainmentOptions = "Basic",
            safetyFeatures = "ABS, Airbags",
            category = "Compact",
            segment = "B",
            description = "A test model"
        )

        val response = restTemplate.postForEntity("/api/v1/models/", invalidModel, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `create a car model with duplicate brand and model`() {
        val model = CarModelDTO(
            id = null,
            brand = "Ford",
            model = "Focus",
            modelYear = 2022,
            dailyPrice = 50.0,
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            motorDisplacement = 1600,
            drivetrain = Drivetrain.FWD,
            engineType = EngineType.Diesel,
            transmissionType = TransmissionType.Automatic,
            airConditioning = true,
            infotainmentOptions = "Standard",
            safetyFeatures = "Airbags",
            category = "Compact",
            segment = "C",
            description = "A compact car"
        )

        // First creation
        restTemplate.postForEntity("/api/v1/models/", model, CarModelDTO::class.java)

        // Second creation with same brand+model
        val duplicateResponse = restTemplate.postForEntity("/api/v1/models/", model, ProblemDetail::class.java)
        assert(duplicateResponse.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `update a car model`() {
        //create
        val dto = CarModelDTO(
            id = null,
            model = "Yariss",
            brand = "Toyota",
            description = "City car",
            category = "City",
            segment = "B",
            modelYear = 2023,
            motorDisplacement = 1500,
            engineType = EngineType.Hybrid,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.FWD,
            dailyPrice = 49.99,
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 300,
            infotainmentOptions = "Apple CarPlay",
            safetyFeatures = "ABS, Airbags",
            airConditioning = true
        )


        val postResponse = restTemplate.postForEntity(
            "/api/v1/models/",
            dto,
            CarModelDTO::class.java
        )

        val id = postResponse.body!!.id!!

        //update
        val updateDTO = CarModelDTO(
            id = null,
            brand = "Brand 3",
            model = "Model 2",
            modelYear = 2020,
            dailyPrice = 40.0,
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 200,
            motorDisplacement = 1400,
            drivetrain = Drivetrain.FWD,
            engineType = EngineType.Petrol,
            transmissionType = TransmissionType.Manual,
            airConditioning = true,
            infotainmentOptions = "Standard",
            safetyFeatures = "Airbags",
            category = "Compact",
            segment = "B",
            description = "Non-existing"
        )

        val updateResponse = restTemplate.exchange(
            "/api/v1/models/$id",
            HttpMethod.PUT,
            HttpEntity(updateDTO, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            CarModelDTO::class.java
        )

        println("Response body: ${updateResponse.body}")
        assert(updateResponse.statusCode == HttpStatus.OK)

    }

    @Test
    fun `update a car model with non-existent ID`() {
        val updateDTO = CarModelDTO(
            id = null,
            brand = "Fake",
            model = "NotFound",
            modelYear = 2020,
            dailyPrice = 40.0,
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 200,
            motorDisplacement = 1400,
            drivetrain = Drivetrain.FWD,
            engineType = EngineType.Petrol,
            transmissionType = TransmissionType.Manual,
            airConditioning = true,
            infotainmentOptions = "Standard",
            safetyFeatures = "Airbags",
            category = "Compact",
            segment = "B",
            description = "Non-existing"
        )

        val entity = HttpEntity(updateDTO)
        val response = restTemplate.exchange("/api/v1/models/9999", HttpMethod.PUT, entity, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `update a car model with invalid fields`() {
        val updateDTO = CarModelDTO(
            id = null,
            brand = "", // Invalid
            model = "Test",
            modelYear = 2200, // Invalid
            dailyPrice = -5.0, // Invalid
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 100,
            motorDisplacement = 1600,
            drivetrain = Drivetrain.FWD,
            engineType = EngineType.Petrol,
            transmissionType = TransmissionType.Manual,
            airConditioning = true,
            infotainmentOptions = "Basic",
            safetyFeatures = "ABS",
            category = "Compact",
            segment = "B",
            description = "Test car"
        )

        val created = restTemplate.postForEntity("/api/v1/models/", updateDTO.copy(brand = "Valid", modelYear = 2020, dailyPrice = 10.0), CarModelDTO::class.java)
        val id = created.body!!.id!!

        val entity = HttpEntity(updateDTO)
        val response = restTemplate.exchange("/api/v1/models/$id", HttpMethod.PUT, entity, ProblemDetail::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `delete model - success`() {
        // Before we create a model
        val dto = CarModelDTO(
            id = null,
            model = "Civic",
            brand = "Honda",
            description = "Reliable",
            category = "Sedan",
            segment = "C",
            modelYear = 2020,
            motorDisplacement = 2000,
            engineType = EngineType.Petrol,
            transmissionType = TransmissionType.Manual,
            drivetrain = Drivetrain.FWD,
            dailyPrice = 59.99,
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            infotainmentOptions = "Android Auto",
            safetyFeatures = "Lane Assist",
            airConditioning = true
        )

        val postResponse = restTemplate.postForEntity(
            "/api/v1/models/",
            dto,
            CarModelDTO::class.java
        )

        println("Response body: ${postResponse.body}")
        assert(postResponse.statusCode == HttpStatus.CREATED)

        val idCreated = postResponse.body!!.id

        val deleteResponse = restTemplate.exchange(
            "/api/v1/models/$idCreated",
            HttpMethod.DELETE,
            HttpEntity<Void>(HttpHeaders()),
            String::class.java
        )

        assert(deleteResponse.statusCode == HttpStatus.OK)
    }

    @Test
    fun `delete model - not found`() {
        val response = restTemplate.exchange(
            "/api/v1/models/9999", HttpMethod.DELETE, null,
            object : ParameterizedTypeReference<Map<String, String>>() {}
        )
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

}