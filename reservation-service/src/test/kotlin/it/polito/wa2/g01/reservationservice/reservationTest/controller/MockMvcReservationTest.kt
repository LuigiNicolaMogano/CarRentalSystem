package it.polito.wa2.g01.reservationservice.reservationTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.dtos.ReservationCreateDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationUpdateDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.Reservation
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.ReservationRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.UserManagementService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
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
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class MockMvcReservationTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var reservationRepository: ReservationRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @MockBean
    lateinit var userManagementService: UserManagementService

    private lateinit var availableVehicle: Vehicle
    private lateinit var rentedVehicle: Vehicle

    @BeforeEach
    fun setup() {
        reservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()

        val carModel = CarModel(
            brand = "Toyota",
            model = "Yaris",
            modelYear = 2023,
            description = "Compact car",
            image = "",
            segment = "B",
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = "Economy",
            engineType = EngineType.Hybrid,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1500,
            airConditioning = true,
            infotainmentOptions = "Bluetooth, USB",
            safetyFeatures = "Airbags, ABS",
            dailyPrice = 45.0
            )
            val savedModel = carModelRepository.save(carModel)


            availableVehicle = vehicleRepository.save(
                Vehicle(
                    licensePlate = "TEST123",
                    vin = "1HGCM82633A004352",
                    kilometersTravelled = 10000,
                    remainingFuel = 60.0,
                    totalFuel = 100.0,
                    model = savedModel
                )
            )
            rentedVehicle = vehicleRepository.save(
                Vehicle(
                    licensePlate = "TEST456",
                    vin = "4CCCM82633A004352",
                    kilometersTravelled = 5000,
                    remainingFuel = 30.0,
                    totalFuel = 80.0,
                    model = savedModel
                )
            )

        reservationRepository.saveAll(
            listOf(
                Reservation(
                    customerId = 5L,
                    vehicle = rentedVehicle,
                    startDate = LocalDateTime.now().plusDays(1),
                    endDate = LocalDateTime.now().plusDays(3),
                    status = ReservationStatus.CREATED
                )
            )
        )

        //val pageable = PageRequest.of(0, 10)
        `when` ( userManagementService.isCustomerEligible(3L)).thenReturn(true)
        `when` ( userManagementService.isCustomerEligible(99L)).thenReturn(false)
        `when` (userManagementService.getUserRoleById(3L)).thenReturn("CUSTOMER")
        /*`when` ( reservationService.getReservationsByCustomerId(1L, PageRequest.of(0, 10) ) )
            .thenReturn(
                PageImpl(
                    listOf(
                        ReservationDTO(
                            customerId = 1L,
                            vehicle = rentedVehicle.toDTO(),
                            startDate = LocalDateTime.now().plusDays(1),
                            endDate = LocalDateTime.now().plusDays(3),
                            status = ReservationStatus.CREATED
                        )
                    )
                )
            )*/

    }


    @Test
    fun `return paginated reservations without filters`() {
        mockMvc.get("/api/v1/reservations/") {
            param("page", "0")
            param("size", "5")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
            MockMvcResultMatchers.jsonPath("$.content.length()").value(5)
        }
    }

    @Test
    fun `get reservations filtered by vehicleId`() {
        mockMvc.get("/api/v1/reservations/") {
            param("vehicleId", "1")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
        }
    }

    @Test
    fun `get reservations filtered by status`() {
        mockMvc.get("/api/v1/reservations/") {
            param("status", "CREATED")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
            MockMvcResultMatchers.jsonPath("$.content[0].status").value("CREATED")
        }
    }

    @Test
    fun `get reservations filtered by date range`() {
        mockMvc.get("/api/v1/reservations/") {
            param("startDate", "2025-04-01T00:00:00")
            param("endDate", "2025-04-03T23:59:59")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.content").isArray()
        }
    }

    @Test
    fun `get reservations - negative page`() {
        mockMvc.get("/api/v1/reservations/") {
            param("page", "-1")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get reservations - size zero`() {
        mockMvc.get("/api/v1/reservations/") {
            param("size", "0")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get reservations - invalid data range`() {
        mockMvc.get("/api/v1/reservations/") {
            param("startDate", "2025-04-10T00:00:00")
            param("endDate", "2025-04-01T00:00:00")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get reservations - invalid vehicleId`() {
        mockMvc.get("/api/v1/reservations/") {
            param("vehicleId", "-5")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get reservations - invalid status`() {
        mockMvc.get("/api/v1/reservations/") {
            param("status", "INVALID_STATUS")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get reservation by valid id`() {
        val customerId=3L
        val request = ReservationCreateDTO(
            customerId = customerId,
            vehicleId = availableVehicle.id,
            startDate = LocalDateTime.now().plusSeconds(600),
            endDate = LocalDateTime.now().plusDays(3)
        )

        val response=mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andReturn()

        val responseBody = response.response.contentAsString
        val createdReservation = objectMapper.readValue(responseBody, ReservationDTO::class.java)
        val reservationId= createdReservation.id



        mockMvc.get("/api/v1/reservations/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$.id").value(reservationId)
        }
    }

    @Test
    fun `get reservation by non-existent id`() {
        val reservationId = 999L

        mockMvc.get("/api/v1/reservations/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `get reservation with invalid id format`() {
        mockMvc.get("/api/v1/reservations/invalid-id") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 400 for invalid customer ID`() {
        val customerId = -5
        mockMvc.get("/api/v1/reservations/customers/$customerId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 400 for negative page`() {
        val customerId = 1L
        mockMvc.get("/api/v1/reservations/customers/$customerId") {
            param("page", "-1")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 400 for size zero`() {
        val customerId = 1L
        mockMvc.get("/api/v1/reservations/customers/$customerId") {
            param("size", "0")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 400 when endDate is before startDate`() {
        val request = ReservationCreateDTO(
            customerId = 1L,
            vehicleId = 2L,
            startDate = LocalDateTime.now().plusDays(5),
            endDate = LocalDateTime.now().plusDays(2)
        )

        mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
            content { contentTypeCompatibleWith("application/problem+json") }
        }
    }

    @Test
    fun `should return 400 when startDate is in the past`() {
        val request = ReservationCreateDTO(
            customerId = 1L,
            vehicleId = 2L,
            startDate = LocalDateTime.now().minusDays(1),
            endDate = LocalDateTime.now().plusDays(2)
        )

        mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 400 when customerId or vehicleId are invalid`() {
        val request = ReservationCreateDTO(
            customerId = -1L,
            vehicleId = 0L,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(3)
        )

        mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should update reservation successfully`() {

        val customerId=3L
        val request = ReservationCreateDTO(
            customerId = customerId,
            vehicleId = availableVehicle.id,
            startDate = LocalDateTime.now().plusSeconds(600),
            endDate = LocalDateTime.now().plusDays(3)
        )

        val response1=mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andReturn()

        val responseBody = response1.response.contentAsString
        val createdReservation = objectMapper.readValue(responseBody, ReservationDTO::class.java)
        val reservationId= createdReservation.id


        val request1 = ReservationUpdateDTO(
            startDate = LocalDateTime.now().plusDays(6),
            endDate = LocalDateTime.now().plusDays(8)
        )

        mockMvc.put("/api/v1/reservations/$reservationId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request1)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value(reservationId) }
        }
    }

    @Test
    fun `should return 400 when reservation ID is negative`() {
        val request = ReservationUpdateDTO(
            startDate = LocalDateTime.now().plusDays(1),
            endDate = LocalDateTime.now().plusDays(3)
        )

        mockMvc.put("/api/v1/reservations/-1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `update - should return 400 when endDate is before startDate`() {
        val request = ReservationUpdateDTO(
            startDate = LocalDateTime.now().plusDays(5),
            endDate = LocalDateTime.now().plusDays(2)
        )

        mockMvc.put("/api/v1/reservations/1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `update - should return 400 when startDate is in the past`() {
        val request = ReservationUpdateDTO(
            startDate = LocalDateTime.now().minusDays(2),
            endDate = LocalDateTime.now().plusDays(2)
        )

        mockMvc.put("/api/v1/reservations/1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `update - should return 404 when reservation is not found`() {
        val request = ReservationUpdateDTO(
            startDate = LocalDateTime.now().plusDays(2),
            endDate = LocalDateTime.now().plusDays(4)
        )

        mockMvc.put("/api/v1/reservations/999") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `delete reservation by valid id`() {
        val customerId=3L
        val request = ReservationCreateDTO(
            customerId = customerId,
            vehicleId = availableVehicle.id,
            startDate = LocalDateTime.now().plusSeconds(600),
            endDate = LocalDateTime.now().plusDays(3)
        )

        val response=mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andReturn()

        val responseBody = response.response.contentAsString
        val createdReservation = objectMapper.readValue(responseBody, ReservationDTO::class.java)
        val reservationId= createdReservation.id

        mockMvc.delete("/api/v1/reservations/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
        }
    }

    @Test
    fun `delete reservation by non-existent id`() {
        val reservationId = 999L

        mockMvc.get("/api/v1/reservations/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }



    @Test
    fun `get reservations for valid customer`() {
        val customerId=3L
        val request = ReservationCreateDTO(
            customerId = customerId,
            vehicleId = availableVehicle.id,
            startDate = LocalDateTime.now().plusSeconds(600),
            endDate = LocalDateTime.now().plusDays(3)
        )

        mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }


        mockMvc.get("/api/v1/reservations/customers/$customerId") {
            param("page", "0")
            param("size", "10")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            MockMvcResultMatchers.jsonPath("$").isArray()
            MockMvcResultMatchers.jsonPath("$[0].userId").value(customerId)
        }
    }


    @Test
    fun `should return 404 if customer does not exist`() {
        val customerId = 99L

        mockMvc.get("/api/v1/reservations/customers/$customerId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect{
            status { isNotFound() }
        }
    }

    @Test
    fun `should create reservation and return 201 with location header`() {
        val request = ReservationCreateDTO(
            customerId = 3L,
            vehicleId = availableVehicle.id,
            startDate = LocalDateTime.now().plusSeconds(600),
            endDate = LocalDateTime.now().plusDays(3)
        )

        mockMvc.post("/api/v1/reservations/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
            jsonPath("$.customerId") { value(3L) }
            jsonPath("$.vehicle.id") { value(availableVehicle.id) }
        }
    }

  /*   */


}