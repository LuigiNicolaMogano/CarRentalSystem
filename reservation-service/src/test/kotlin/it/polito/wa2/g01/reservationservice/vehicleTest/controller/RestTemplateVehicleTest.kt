package it.polito.wa2.g01.reservationservice.vehicleTest.controller

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.entities.*
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateVehicleTest : IntegrationTest() {

    @Autowired
    private lateinit var objectMapper: com.fasterxml.jackson.databind.ObjectMapper

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Test
    fun `get list of vehicles`() {
        val response: ResponseEntity<String> = restTemplate.getForEntity("/api/v1/vehicles/", String::class.java)
        assert(response.statusCode == HttpStatus.OK)
        assert(response.hasBody())
        println("Response body: ${response.body}")
        assert(response.body?.contains("\"content\"") == true)
    }

    @Test
    fun `get vehicle by valid ID`() {
        val vehicleId = 1L
        val response = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId",
            HttpMethod.GET,
            HttpEntity<Void>(HttpHeaders()),
            VehicleDTO::class.java
        )
        println("Response body: ${response.body}")
        assert(response.statusCode == HttpStatus.OK)
        assert(response.body?.id == 1L)
    }

    @Test
    fun `try to get vehicle by non-existing ID`() {
        val vehicleId = 9999L
        val response = restTemplate.getForEntity("/api/v1/vehicles/$vehicleId", String::class.java)
        println("Response status code: ${response.statusCode}")
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }



    @Test
    fun `add new vehicle successfully`() {
        val carModelRequest = CarModel(
            brand = "FIAT",
            model = "Smart",
            modelYear = 2015,
            description = "Test model",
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

        val carModelResponse = restTemplate.postForEntity("/api/v1/models/", carModelRequest, CarModelDTO::class.java)
        Assertions.assertEquals(HttpStatus.CREATED, carModelResponse.statusCode)
        val savedCarModel = carModelResponse.body!!
        Assertions.assertNotNull(savedCarModel.id)

        val vehicleDTO = VehicleDTO(
            id = null,
            licensePlate = "ABCB23",
            vin = "6HGBH41SXMN108186",
            kilometersTravelled = 1000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = savedCarModel
        )

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }

        val request = HttpEntity(vehicleDTO, headers)

        val response = restTemplate.exchange(
            "/api/v1/vehicles/",
            HttpMethod.POST,
            request,
            String::class.java
        )

        println("Response status: ${response.statusCode}")
        println("Response body: ${response.body}")

        assert(response.statusCode == HttpStatus.CREATED)

        val createdVehicle = objectMapper.readValue(response.body, VehicleDTO::class.java)

        assert(createdVehicle.licensePlate == vehicleDTO.licensePlate)
        assert(createdVehicle.vin == vehicleDTO.vin)
        assert(createdVehicle.kilometersTravelled == vehicleDTO.kilometersTravelled)
    }

    @Test
    fun `add new vehicle with invalid data`() {
        val invalidVehicleDTO = VehicleDTO(
            id = null,
            licensePlate = "ABO123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = -500,  // Negative value
            remainingFuel = -5.0,  // Negative value
            totalFuel = 50.0,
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

        val createResponse = restTemplate.exchange(
            "/api/v1/vehicles/",
            HttpMethod.POST,
            HttpEntity(invalidVehicleDTO, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            ProblemDetail::class.java
        )

        println("Response body: ${createResponse.body}")
        assert(createResponse.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `update existing vehicle`() {
        val carModelRequest = CarModel(
            brand = "FIAT",
            model = "PuntoPanda",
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

        val carModelResponse = restTemplate.postForEntity("/api/v1/models/", carModelRequest, CarModelDTO::class.java)
        Assertions.assertEquals(HttpStatus.CREATED, carModelResponse.statusCode)
        val savedCarModel = carModelResponse.body!!
        Assertions.assertNotNull(savedCarModel.id)

        val vehicleDTO = VehicleDTO(
            id=null,
            licensePlate = "ABCU23",
            vin = "2HGBH41SXMN108186",
            kilometersTravelled = 1000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = savedCarModel
        )

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }

        val request = HttpEntity(vehicleDTO, headers)

        val response = restTemplate.exchange(
            "/api/v1/vehicles/",
            HttpMethod.POST,
            request,
            String::class.java
        )

       val createdVehicleId = objectMapper.readValue(response.body, VehicleDTO::class.java).id



        val vehicleUpdate = VehicleDTO(
            id = null,
            licensePlate = "ABCU23",
            vin = "2HGBH41SXMN108186",
            kilometersTravelled = 1500, //change
            remainingFuel = 75.0,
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

        val updateResponse = restTemplate.exchange(
            "/api/v1/vehicles/${createdVehicleId}",
            HttpMethod.PUT,
            HttpEntity(vehicleUpdate, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            VehicleDTO::class.java
        )

        println("Response body: ${updateResponse.body}")
        assert(updateResponse.statusCode == HttpStatus.OK)
        assert(updateResponse.body?.licensePlate == "ABCU23")
    }

    @Test
    fun `update vehicle with invalid data`() {
        //create
        val vehicle = VehicleDTO(
            licensePlate = "ABCF23",
            vin = "4HGBH41SXMN108186",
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

        val response = restTemplate.exchange(
            "/api/v1/vehicles/",
            HttpMethod.POST,
            HttpEntity(vehicle, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            VehicleDTO::class.java
        )

        val vehicleDTO = VehicleDTO(
            id = null,
            licensePlate = "ABCF23",
            vin = "1HGBH41SXMN108186",
            kilometersTravelled = -1000, //negative value
            remainingFuel = -50.0, //negative value
            totalFuel = 60.0,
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

        val updateResponse = restTemplate.exchange(
            "/api/v1/vehicles/${response.body!!.id}",
            HttpMethod.PUT,
            HttpEntity(vehicleDTO, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            ProblemDetail::class.java
        )

        println("Response body: ${updateResponse.body}")
        assert(updateResponse.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `try to update non-existing vehicle`() {
        val vehicleId = 999L // non-existing id
        val vehicleDTO = VehicleDTO(
            id = null,
            licensePlate = "XY987ZT",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 5000,
            remainingFuel = 30.0,
            totalFuel = 40.0,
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

        val updateResponse = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId",
            HttpMethod.PUT,
            HttpEntity(vehicleDTO, HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            ProblemDetail::class.java
        )

        println("Response body: ${updateResponse.body}")
        assert(updateResponse.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `get available vehicles by date range`() {
        val fromDate = LocalDateTime.now().plusDays(1)
        val toDate = LocalDateTime.now().plusDays(7)
        val url = "/api/v1/vehicles/available-vehicles?from=$fromDate&to=$toDate&page=0&size=5"
        val response = restTemplate.getForEntity(url, String::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body?.contains("content") == true)
    }

    @Test
    fun `handle invalid date range for available vehicles`() {
        val fromDate = LocalDateTime.now().minusDays(1)
        val toDate = LocalDateTime.now().minusDays(2)
        val url = "/api/v1/vehicles/available-vehicles?from=$fromDate&to=$toDate&page=0&size=5"

        val response = restTemplate.getForEntity(url, String::class.java)
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `delete vehicle by ID`() {


        val carModelRequest = CarModel(
            brand = "FIAT",
            model = "Panda500",
            modelYear = 2015,
            description = "Test model",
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

        val carModelResponse = restTemplate.postForEntity("/api/v1/models/", carModelRequest, CarModelDTO::class.java)
        Assertions.assertEquals(HttpStatus.CREATED, carModelResponse.statusCode)
        val savedCarModel = carModelResponse.body!!
        Assertions.assertNotNull(savedCarModel.id)


        val vehicleDTO = VehicleDTO(
            id = null,
            licensePlate = "ABCB23",
            vin = "6HGBH41SXMN108186",
            kilometersTravelled = 1000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = savedCarModel
        )

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }

        val request = HttpEntity(vehicleDTO, headers)


        val response = restTemplate.exchange(
            "/api/v1/vehicles/",
            HttpMethod.POST,
            request,
            String::class.java
        )

        val vehicleId =objectMapper.readValue(response.body, VehicleDTO::class.java).id
        val deleteResponse = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId",
            HttpMethod.DELETE,
            HttpEntity<Void>(HttpHeaders()),
            Map::class.java
        )

        assert(deleteResponse.statusCode == HttpStatus.OK)
        println("Response body: ${deleteResponse.body}")
        assert(deleteResponse.body?.get("message") == "Vehicle deleted successfully")
    }

    @Test
    fun `try to delete non-existing vehicle`() {
        val vehicleId = 999L
        val deleteResponse = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId",
            HttpMethod.DELETE,
            HttpEntity<Void>(HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
            }),
            ProblemDetail::class.java
        )

        println("Response body: ${deleteResponse.body}")
        assert(deleteResponse.statusCode == HttpStatus.NOT_FOUND)
    }
}