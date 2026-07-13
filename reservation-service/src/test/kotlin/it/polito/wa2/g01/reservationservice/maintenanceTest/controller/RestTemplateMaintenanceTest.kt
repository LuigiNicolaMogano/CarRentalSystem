package it.polito.wa2.g01.reservationservice.maintenanceTest.controller

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.dtos.MaintenanceDTO
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateMaintenanceTest : IntegrationTest() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `get all maintenances for a vehicle`() {
        val vehicleId = 1L
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/",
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
        assert(content.size() != 0)
    }

    @Test
    fun `get maintenances for vehicle with no maintenance records`() {
        //create a new vehicle
        val vehicleDTO = VehicleDTO(
            licensePlate = "ABCW23",
            vin = "1HGBH41SXMN108186",
            kilometersTravelled = 1000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = CarModelDTO(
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
        )

        val responseV = restTemplate.postForEntity("/api/v1/vehicles/", vehicleDTO, VehicleDTO::class.java)

        val vehicleId = responseV.body?.id // Maintenance-free vehicle ID
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/",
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
        assert(content.size() == 0)
    }

    @Test
    fun `get maintenances for non-existing vehicle`() {
        val vehicleId = 999L
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Response status code: ${response.statusCode}")
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `get maintenances with date range`() {
        val vehicleId = 1L
        val startDate = "2025-01-01"
        val endDate = "2025-04-01"
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/?startDate=$startDate&endDate=$endDate",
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
        assert(content.all {
            val itemStart = LocalDate.parse(it["startDate"].asText())
            val itemEnd = LocalDate.parse(it["endDate"].asText())
            itemStart.isAfter(LocalDate.parse(startDate)) && itemEnd.isBefore(LocalDate.parse(endDate))
        })
    }

    @Test
    fun `get maintenances with invalid date range`() {
        val vehicleId = 1L
        val startDate = "2025-04-10"
        val endDate = "2025-04-01" // startDate after endDate
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/?startDate=$startDate&endDate=$endDate",
            HttpMethod.GET,
            null,
            String::class.java
        )

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body!!.contains("Invalid date range"))
    }

    @Test
    fun `get specific maintenance by ID`() {
        val vehicleId = 1L
        val maintenanceId = 1L
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId",
            HttpMethod.GET,
            null,
            MaintenanceDTO::class.java
        )

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body!!.id == maintenanceId)
    }

    @Test
    fun `get non-existing maintenance record`() {
        val vehicleId = 1L
        val maintenanceId = 999L // ID of a maintenance that not exist
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.NOT_FOUND)
        assert(response.body!!.contains("Maintenance record not found"))
    }

    @Test
    fun `create a new maintenance record`() {
        val vehicleId = 1L
        val maintenanceDTO = MaintenanceDTO(
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusDays(1),
            description = "Oil change",
            status = MaintenanceStatus.COMPLETED,
            vehicleId = vehicleId
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/",
            HttpMethod.POST,
            HttpEntity(maintenanceDTO),
            MaintenanceDTO::class.java
        )

        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body!!.description == "Oil change")
    }

    @Test
    fun `create maintenance with invalid date range`() {
        val vehicleId = 1L
        val maintenanceDTO = MaintenanceDTO(
            startDate = LocalDate.now(),
            endDate = LocalDate.now().minusDays(1), // endDate before of startDate
            description = "Oil change",
            status = MaintenanceStatus.COMPLETED,
            vehicleId = vehicleId
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/",
            HttpMethod.POST,
            HttpEntity(maintenanceDTO),
            String::class.java
        )

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `create maintenance with invalid request body`() {
        val vehicleId = 1L
        val maintenanceDTO = MaintenanceDTO(
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusDays(1),
            description = "", // Empty description
            status = MaintenanceStatus.COMPLETED,
            vehicleId = vehicleId
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/",
            HttpMethod.POST,
            HttpEntity(maintenanceDTO),
            String::class.java
        )

        println("Response status code: ${response.statusCode}")
        println("Raw JSON: ${response.body}")
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body!!.contains("Invalid request content."))
    }

    @Test
    fun `update maintenance record`() {
        val vehicleId = 1L
        val maintenanceId = 1L
        val maintenanceDTO = MaintenanceDTO(
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusDays(2),
            description = "Tire change",
            status = MaintenanceStatus.IN_PROGRESS,
            vehicleId = vehicleId
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId",
            HttpMethod.PUT,
            HttpEntity(maintenanceDTO),
            MaintenanceDTO::class.java
        )

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body!!.description == "Tire change")
    }

    @Test
    fun `update non-existing maintenance record`() {
        val vehicleId = 1L
        val maintenanceId = 999L // ID that non exist
        val maintenanceDTO = MaintenanceDTO(
            startDate = LocalDate.now(),
            endDate = LocalDate.now().plusDays(2),
            description = "Tire change",
            status = MaintenanceStatus.IN_PROGRESS,
            vehicleId = vehicleId
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId",
            HttpMethod.PUT,
            HttpEntity(maintenanceDTO),
            String::class.java
        )

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `update maintenance with invalid date range`() {
        val vehicleId = 1L
        val maintenanceId = 1L
        val maintenanceDTO = MaintenanceDTO(
            startDate = LocalDate.now(),
            endDate = LocalDate.now().minusDays(1), // endDate before of startDate
            description = "Tire change",
            status = MaintenanceStatus.IN_PROGRESS,
            vehicleId = vehicleId
        )

        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId",
            HttpMethod.PUT,
            HttpEntity(maintenanceDTO),
            String::class.java
        )

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body!!.contains("Date range is invalid"))
    }

}