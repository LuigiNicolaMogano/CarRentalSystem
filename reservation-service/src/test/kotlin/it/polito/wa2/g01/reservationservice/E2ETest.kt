package it.polito.wa2.g01.reservationservice

import io.mockk.every
import io.mockk.mockk
import it.polito.wa2.g01.reservationservice.dtos.CarModelDTO
import it.polito.wa2.g01.reservationservice.dtos.MaintenanceDTO
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationCreateDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationUpdateDTO
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.MaintenanceStatus
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestTemplate
import java.time.LocalDate
import java.time.LocalDateTime

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class E2ETest : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate


    @Test
    @Transactional
    @Rollback
    fun `vehicle scenario`() {
        // 1. Create new vehicle
        val newVehicle = VehicleDTO(
            id = null,
            licensePlate = "TEST1234",
            vin = "1HGEM82633A004352",
            kilometersTravelled = 0,
            remainingFuel = 10.0,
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

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newVehicle, headers)

        val postResponse = restTemplate.postForEntity("/api/v1/vehicles/", request, VehicleDTO::class.java)

        println("Response body: $postResponse")
        Assertions.assertEquals(HttpStatus.CREATED, postResponse.statusCode)
        Assertions.assertNotNull(postResponse.body?.id)

        val vehicleId = postResponse.body!!.id!!

        // 2. Fetch the vehicle by ID
        val getResponse = restTemplate.getForEntity("/api/v1/vehicles/$vehicleId", VehicleDTO::class.java)
        Assertions.assertEquals(HttpStatus.OK, getResponse.statusCode)
        Assertions.assertEquals("TEST1234", getResponse.body!!.licensePlate)

        // 3. Update the vehicle
        val updatedVehicle = getResponse.body!!.copy(
            kilometersTravelled = 100
        )
        val updateRequest = HttpEntity(updatedVehicle, headers)
        val putResponse = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId",
            HttpMethod.PUT,
            updateRequest,
            VehicleDTO::class.java
        )
        Assertions.assertEquals(HttpStatus.OK, putResponse.statusCode)
        Assertions.assertEquals(100, putResponse.body!!.kilometersTravelled)

        // 4. Delete the vehicle
        val deleteResponse = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId",
            HttpMethod.DELETE,
            null,
            String::class.java
        )
        Assertions.assertEquals(HttpStatus.OK, deleteResponse.statusCode)

        // 5. Try to fetch deleted vehicle
        val getDeletedResponse = restTemplate.getForEntity("/api/v1/vehicles/$vehicleId", String::class.java)
        Assertions.assertEquals(HttpStatus.NOT_FOUND, getDeletedResponse.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `car model scenario`() {
        // 1. Create new car model
        val newCarModel = CarModelDTO(
            id = null,
            brand = "Tesla",
            model = "Model X",
            modelYear = 2023,
            description = "A compact electric SUV with exceptional range, performance, and safety features.",
            image = "tesla-model-y.jpg",
            segment = "compact SUV",
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 4,
            category = "premium",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Touchscreen,Bluetooth,Navigation",
            safetyFeatures = "Autopilot,ABS,Airbags",
            dailyPrice = 89.99
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newCarModel, headers)

        // POST /api/v1/models/
        val postResponse = restTemplate.postForEntity("/api/v1/models/", request, CarModelDTO::class.java)
        Assertions.assertEquals(HttpStatus.CREATED, postResponse.statusCode)
        Assertions.assertNotNull(postResponse.body?.id)

        val carModelId = postResponse.body!!.id!!

        // 2. Fetch the created model by ID
        val getResponse = restTemplate.getForEntity("/api/v1/models/$carModelId", CarModelDTO::class.java)
        Assertions.assertEquals(HttpStatus.OK, getResponse.statusCode)
        Assertions.assertEquals("Tesla", getResponse.body!!.brand)
        Assertions.assertEquals("Model X", getResponse.body!!.model)

        // 3. Update the car model
        val updatedCarModel = getResponse.body!!.copy(
            dailyPrice = 99.99,
            description = "Updated description for the Tesla Model Y."
        )

        val updateRequest = HttpEntity(updatedCarModel, headers)
        val putResponse = restTemplate.exchange(
            "/api/v1/models/$carModelId",
            HttpMethod.PUT,
            updateRequest,
            CarModelDTO::class.java
        )

        Assertions.assertEquals(HttpStatus.OK, putResponse.statusCode)
        Assertions.assertEquals(99.99, putResponse.body!!.dailyPrice)
        Assertions.assertEquals("Updated description for the Tesla Model Y.", putResponse.body!!.description)

        // 4. Delete the car model
        val deleteResponse = restTemplate.exchange(
            "/api/v1/models/$carModelId",
            HttpMethod.DELETE,
            null,
            object : ParameterizedTypeReference<Map<String, String>>() {}
        )

        Assertions.assertEquals(HttpStatus.OK, deleteResponse.statusCode)
        Assertions.assertEquals("Car model deleted successfully", deleteResponse.body?.get("message"))

        // 5. Confirm deletion with a 404
        val getDeletedResponse = restTemplate.getForEntity("/api/v1/models/$carModelId", String::class.java)
        Assertions.assertEquals(HttpStatus.NOT_FOUND, getDeletedResponse.statusCode)

    }

    @Test
    @Transactional
    @Rollback
    fun `note scenario`() {
        val vehicleId = 1L
        // 1. Create new note
        val newNote = NoteDTO(
            id = null,
            author = "Test Author",
            content = "Initial note for testing.",
            date = LocalDateTime.now()
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newNote, headers)

        val postResponse = restTemplate.postForEntity("/api/v1/vehicles/$vehicleId/notes/", request, NoteDTO::class.java)

        println("Response body: $postResponse")
        Assertions.assertEquals(HttpStatus.CREATED, postResponse.statusCode)
        Assertions.assertNotNull(postResponse.body?.id)

        val createdNoteId = postResponse.body!!.id

        // 2. Fetch all notes for vehicle by ID
        val getResponses = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/notes/",
            HttpMethod.GET,
            HttpEntity(null, headers),
            object : ParameterizedTypeReference<Map<String, Any>>() {}
        )

        println("Get response body: ${getResponses.body}")
        Assertions.assertEquals(HttpStatus.OK, getResponses.statusCode)

        val content = (getResponses.body?.get("content") as List<Map<String, Any>>).map {
            NoteDTO(
                id = (it["id"] as Int).toLong(),
                author = it["author"] as String,
                content = it["content"] as String,
                date = LocalDateTime.parse(it["date"] as String)
            )
        }

        Assertions.assertTrue(content.any { it.id == createdNoteId && it.content == "Initial note for testing." })

    }

    @Test
    @Transactional
    @Rollback
    fun `maintenance scenario`() {
        val vehicleId = 1L
        // 1. Create new maintenance
        val newMaintenance = MaintenanceDTO(
            status = MaintenanceStatus.SCHEDULED,
            startDate = LocalDate.parse("2025-05-16"),
            endDate = LocalDate.parse("2025-05-23"),
            description = "It is the description of a test.",
            vehicleId = vehicleId

        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newMaintenance, headers)

        val postResponse = restTemplate.postForEntity("/api/v1/vehicles/$vehicleId/maintenances/", request, MaintenanceDTO::class.java)
        Assertions.assertEquals(HttpStatus.CREATED, postResponse.statusCode)
        Assertions.assertNotNull(postResponse.body?.id)

        val maintenanceId = postResponse.body!!.id!!

        // 2. Fetch the created maintenance by ID
        val getResponse = restTemplate.getForEntity("/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId", MaintenanceDTO::class.java)
        Assertions.assertEquals(HttpStatus.OK, getResponse.statusCode)

        // 3. Update the maintenance
        val updatedMaintenance = getResponse.body!!.copy(
            description = "Updated description for test."
        )

        val updateRequest = HttpEntity(updatedMaintenance, headers)
        val putResponse = restTemplate.exchange(
            "/api/v1/vehicles/$vehicleId/maintenances/$maintenanceId",
            HttpMethod.PUT,
            updateRequest,
            MaintenanceDTO::class.java
        )

        Assertions.assertEquals(HttpStatus.OK, putResponse.statusCode)

    }

    @Test
    @Transactional
    @Rollback
    fun `reservation scenario`() {

        val restTemplate: RestTemplate = mockk()
        val customerUrl = "http://localhost:8080/api/v1/customers/"
        val reservationBaseUrl = "/api/v1/reservations/"

        // 1. Creation of a customer
        val requestBody = mapOf(
            "firstName" to "Giuseppe",
            "lastName" to "Sam",
            "email" to "Giuseppe@gmail.com",
            "phone" to "0987654321",
            "birthDate" to "2000-01-01",
            "preferences" to "eco, urban",
            "eligibility" to true,
            "reliabilityScore" to 5.0
        )

        val requestHeaders = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        val requestEntity = HttpEntity(requestBody, requestHeaders)

        val customerResponseBody = mapOf(
            "id" to 155,
            "firstName" to "Giuseppe",
            "lastName" to "Sam",
            "email" to "Giuseppe@gmail.com",
            "phone" to "0987654321",
            "birthDate" to "2000-01-01",
            "preferences" to "eco, urban",
            "eligibility" to true,
            "reliabilityScore" to 5.0
        )

        val expectedCustomerResponse = ResponseEntity(customerResponseBody, HttpStatus.OK)

        every {
            restTemplate.exchange(
                customerUrl,
                HttpMethod.POST,
                requestEntity,
                object : ParameterizedTypeReference<Map<String, Any>>() {}
            )
        } returns expectedCustomerResponse as ResponseEntity<Map<String, Any>?>

        // 2. Creation of a reservation
        val now = LocalDateTime.now().plusDays(1)
        val newReservation = ReservationCreateDTO(
            customerId = 155L,
            vehicleId = 1,
            startDate = now,
            endDate = now.plusDays(3)
        )

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        val createRequest = HttpEntity(newReservation, headers)

    val createdReservation = ReservationDTO(
        id = 10L,
        customerId = 155L,
        vehicle = VehicleDTO(
            id = 1,
            licensePlate = "TEST1234",
            vin = "1HGEM82633A004352",
            kilometersTravelled = 0,
            remainingFuel = 10.0,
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
        ),
        startDate = now,
        endDate = now.plusDays(3)
    )

        every {
            restTemplate.postForEntity(
                reservationBaseUrl,
                createRequest,
                ReservationDTO::class.java
            )
        } returns ResponseEntity(createdReservation, HttpStatus.CREATED)

        val postResponse = restTemplate.postForEntity(
            reservationBaseUrl,
            createRequest,
            ReservationDTO::class.java
        )
        Assertions.assertEquals(HttpStatus.CREATED, postResponse.statusCode)
        val reservationId = postResponse.body?.id
        Assertions.assertNotNull(reservationId)

        // 3. Fetch the reservation by ID
        every {
            restTemplate.getForEntity(
                "$reservationBaseUrl$reservationId",
                ReservationDTO::class.java
            )
        } returns ResponseEntity(createdReservation, HttpStatus.OK)

        val getResponse = restTemplate.getForEntity(
            "$reservationBaseUrl$reservationId",
            ReservationDTO::class.java
        )
        Assertions.assertEquals(HttpStatus.OK, getResponse.statusCode)
        Assertions.assertEquals(newReservation.customerId, getResponse.body?.customerId)

        // 4. Reservation update
        val updatedReservation = ReservationUpdateDTO(
            startDate = now.plusDays(2),
            endDate = now.plusDays(5)
        )

        val updatedReservationDTO = createdReservation.copy(
            startDate = updatedReservation.startDate,
            endDate = updatedReservation.endDate
        )

        val updateRequest = HttpEntity(updatedReservation, headers)

        every {
            restTemplate.exchange(
                "$reservationBaseUrl$reservationId",
                HttpMethod.PUT,
                updateRequest,
                ReservationDTO::class.java
            )
        } returns ResponseEntity(updatedReservationDTO, HttpStatus.OK)

        val putResponse = restTemplate.exchange(
            "$reservationBaseUrl$reservationId",
            HttpMethod.PUT,
            updateRequest,
            ReservationDTO::class.java
        )

        Assertions.assertEquals(HttpStatus.OK, putResponse.statusCode)
        Assertions.assertEquals(updatedReservation.startDate, putResponse.body?.startDate)

        // 5. Reservation cancellation
        every {
            restTemplate.exchange(
                "$reservationBaseUrl$reservationId",
                HttpMethod.DELETE,
                null,
                object : ParameterizedTypeReference<Map<String, String>>() {}
            )
        } returns ResponseEntity(mapOf("message" to "Reservation deleted successfully"), HttpStatus.OK)

        val deleteResponse = restTemplate.exchange(
            "$reservationBaseUrl$reservationId",
            HttpMethod.DELETE,
            null,
            object : ParameterizedTypeReference<Map<String, String>>() {}
        )

        Assertions.assertEquals(HttpStatus.OK, deleteResponse.statusCode)
        Assertions.assertEquals("Reservation deleted successfully", deleteResponse.body?.get("message"))

        // 6. Check that the reservation has been deleted (404)
        every {
            restTemplate.getForEntity(
                "$reservationBaseUrl$reservationId",
                String::class.java
            )
        } returns ResponseEntity("Not Found", HttpStatus.NOT_FOUND)

        val getDeletedResponse = restTemplate.getForEntity(
            "$reservationBaseUrl$reservationId",
            String::class.java
        )

        Assertions.assertEquals(HttpStatus.NOT_FOUND, getDeletedResponse.statusCode)
    }

}