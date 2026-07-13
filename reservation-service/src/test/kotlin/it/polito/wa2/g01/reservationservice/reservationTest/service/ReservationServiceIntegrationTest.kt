package it.polito.wa2.g01.reservationservice.reservationTest.service

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.controllers.CustomerNotEligibleException
import it.polito.wa2.g01.reservationservice.controllers.ReservationNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.ReservationStatusException
import it.polito.wa2.g01.reservationservice.controllers.VehicleMismatchException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotAvailableException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.ReservationCreateDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationUpdateDTO
import it.polito.wa2.g01.reservationservice.dtos.ReturnVehicleDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.Reservation
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.entities.VehicleStatus
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.ReservationRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.ReservationService
import it.polito.wa2.g01.reservationservice.services.UserManagementService
import it.polito.wa2.g01.reservationservice.services.VehicleService
import org.junit.Assert.assertThrows
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.TestPropertySource
import java.time.LocalDateTime

@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class ReservationServiceIntegrationTest : IntegrationTest() {


    @Autowired
    private lateinit var reservationService: ReservationService

    @Autowired
    private lateinit var reservationRepository: ReservationRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository


    private lateinit var availableVehicle: Vehicle
    private lateinit var rentedVehicle: Vehicle

    lateinit var now: LocalDateTime


    @MockBean
    lateinit var userManagementService: UserManagementService

    @MockBean
    lateinit var vehicleService: VehicleService



    @BeforeEach
    fun setup() {
        reservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()

        now = LocalDateTime.of(2025, 4, 29, 12, 0)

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
                    customerId = 1L,
                    vehicle = rentedVehicle,
                    startDate = now.plusDays(1),
                    endDate = now.plusDays(3),
                    status = ReservationStatus.CREATED
                ),
                Reservation(
                    customerId = 2L,
                    vehicle = rentedVehicle,
                    startDate = now.plusDays(8),
                    endDate = now.plusDays(9),
                    status = ReservationStatus.PICKED_UP
                ),
                Reservation(
                    customerId = 3L,
                    vehicle = availableVehicle,
                    startDate = now.plusDays(6),
                    endDate = now.plusDays(7),
                    status = ReservationStatus.CANCELLED
                )
            )
        )

        `when` ( userManagementService.isCustomerEligible(3L)).thenReturn(true)
        `when` ( userManagementService.isCustomerEligible(99L)).thenReturn(false)

        `when` ( vehicleService.getCurrentStatus(availableVehicle.id)).thenReturn(VehicleStatus.AVAILABLE)
        `when` ( vehicleService.getCurrentStatus(rentedVehicle.id)).thenReturn(VehicleStatus.RENTED)

    }



    /*************************
     * GET ALL RESERVATIONS TESTS
     ************************/

    @Test
    fun `getAllReservations with null filters returns all reservations`() {
        val page = reservationService.getAllReservations(
            vehicleId = null,
            status = null,
            startDate = null,
            endDate = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(3, page.totalElements)
    }

    @Test
    fun `getAllReservations by vehicleId and status returns correct result`() {
        val page = reservationService.getAllReservations(
            vehicleId = rentedVehicle.id,
            status = ReservationStatus.CREATED,
            startDate = null,
            endDate = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(1, page.totalElements)
        val dto = page.content.first()
        Assertions.assertEquals(ReservationStatus.CREATED, dto.status)
        Assertions.assertEquals(rentedVehicle.id, dto.vehicle.id)
    }

    @Test
    fun `getAllReservations with no match returns empty result`() {
        val page = reservationService.getAllReservations(
            vehicleId = 9999,
            status = ReservationStatus.CREATED,
            startDate = LocalDateTime.now().minusYears(1),
            endDate = LocalDateTime.now().minusMonths(6),
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertTrue(page.isEmpty)
    }


    @Test
    fun `getAllReservations by date range filters correctly`() {
        val now = LocalDateTime.now()
        val page = reservationService.getAllReservations(
            vehicleId = null,
            status = null,
            startDate = now.plusDays(1),
            endDate = now.plusDays(4),
            pageable = PageRequest.of(0, 10)
        )


        Assertions.assertEquals(0, page.totalElements)
    }



    /***
     * GET RESERVATION BY ID TESTS
     */
    @Test
    fun `getReservationById returns the correct reservation`() {
        val reservation = reservationRepository.findAll().first()

        val dto = reservationService.getReservationById(reservation.id)

        Assertions.assertEquals(reservation.id, dto.id)
        Assertions.assertEquals(reservation.customerId, dto.customerId)
        Assertions.assertEquals(reservation.status, dto.status)
        Assertions.assertEquals(reservation.vehicle.id, dto.vehicle.id)
    }

    @Test
    fun `getReservationById throws ReservationNotFoundException when not found`() {
        val nonExistentId = 999999L

        val exception = Assertions.assertThrows(ReservationNotFoundException::class.java) {
            reservationService.getReservationById(nonExistentId)
        }

        Assertions.assertTrue(exception.message!!.contains(nonExistentId.toString()))
    }



    /*************************
     GET RESERVATION BY CUSTOMER ID TESTS
     ************************/
    @Test
    fun `getReservationsByCustomerId returns reservations for given customer`() {
        val page = reservationService.getReservationsByCustomerId(1L, PageRequest.of(0, 10))

        Assertions.assertEquals(1, page.totalElements)
        val dto = page.content.first()
        Assertions.assertEquals(1L, dto.customerId)
        Assertions.assertEquals(rentedVehicle.id, dto.vehicle.id)
    }



    /*************************
     * CREATE RESERVATION TESTS
     ************************/


    @Test
    fun `createReservation creates a reservation successfully`() {
        val dto = ReservationCreateDTO(
            customerId = 3L,
            vehicleId = availableVehicle.id,
            startDate = now.plusDays(6),
            endDate = now.plusDays(8)
        )

        val result = reservationService.createReservation(dto)

        Assertions.assertNotNull(result.id)
        Assertions.assertEquals(dto.customerId, result.customerId)
        Assertions.assertEquals(dto.vehicleId, result.vehicle.id)
        Assertions.assertEquals(dto.startDate, result.startDate)
        Assertions.assertEquals(dto.endDate, result.endDate)
    }




    @Test
    fun `createReservation throws VehicleNotFoundException when vehicle does not exist`() {
        val dto = ReservationCreateDTO(
            customerId = 3L,
            vehicleId = 9999L,
            startDate = now.plusDays(6),
            endDate = now.plusDays(8)
        )

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            reservationService.createReservation(dto)
        }
    }

    @Test
    fun `createReservation throws CustomerNotEligibleException when customer is not eligible`() {
        val dto = ReservationCreateDTO(
            customerId = 99L,
            vehicleId = availableVehicle.id,
            startDate = now.plusDays(6),
            endDate = now.plusDays(8)
        )

        assertThrows(CustomerNotEligibleException::class.java) {
            reservationService.createReservation(dto)
        }
    }


    @Test
    fun `createReservation throws VehicleNotAvailableException when vehicle is already booked`() {
        val dto = ReservationCreateDTO(
            customerId = 3L,
            vehicleId = rentedVehicle.id,
            startDate = now.plusDays(2),
            endDate = now.plusDays(4)
        )

        assertThrows(VehicleNotAvailableException::class.java) {
            reservationService.createReservation(dto)
        }
    }



    /*************************
     * UPDATE RESERVATION TESTS
     ************************/
    @Test
    fun `updateReservation updates reservation successfully`() {
        val existing = reservationRepository.findAll().first { it.status == ReservationStatus.CREATED }

        val updatedDto = ReservationUpdateDTO(
            startDate = existing.startDate.plusDays(2),
            endDate = existing.endDate.plusDays(2)
        )

        val result = reservationService.updateReservation(existing.id, updatedDto)

        Assertions.assertEquals(updatedDto.startDate, result.startDate)
        Assertions.assertEquals(updatedDto.endDate, result.endDate)
    }


    @Test
    fun `updateReservation throws ReservationNotFoundException when reservation does not exist`() {
        val dto = ReservationUpdateDTO(
            startDate = now.plusDays(10),
            endDate = now.plusDays(12)
        )

        Assertions.assertThrows(ReservationNotFoundException::class.java) {
            reservationService.updateReservation(9999L, dto)
        }
    }


    @Test
    fun `updateReservation throws ReservationStatusException when reservation status is not CREATED`() {
        val existing = reservationRepository.findAll().first { it.status == ReservationStatus.CANCELLED }

        val dto = ReservationUpdateDTO(
            startDate = existing.startDate.plusDays(1),
            endDate = existing.endDate.plusDays(1)
        )

        Assertions.assertThrows(ReservationStatusException::class.java) {
            reservationService.updateReservation(existing.id, dto)
        }
    }


    @Test
    fun `updateReservation throws VehicleNotAvailableException when vehicle not available in new range`() {
        val createdReservation = reservationRepository.findAll().first { it.status == ReservationStatus.CREATED }

        reservationRepository.save(
            Reservation(
                customerId = 999L,
                vehicle = rentedVehicle,
                startDate = now.plusDays(10),
                endDate = now.plusDays(12),
                status = ReservationStatus.CREATED
            )
        )

        val dto = ReservationUpdateDTO(
            startDate = now.plusDays(10),
            endDate = now.plusDays(12)
        )

        Assertions.assertThrows(VehicleNotAvailableException::class.java) {
            reservationService.updateReservation(createdReservation.id, dto)
        }
    }



    /*************************
     * DELETE RESERVATION TESTS
     ************************/
    @Test
    fun `deleteReservation successfully deletes existing reservation`() {
        val reservation = reservationRepository.findAll().first()

        reservationService.deleteReservation(reservation.id)

        val exists = reservationRepository.existsById(reservation.id)
        Assertions.assertFalse(exists, "Reservation should have been deleted")
    }

    @Test
    fun `deleteReservation throws exception if reservation does not exist`() {
        val nonExistentId = 9999L

        Assertions.assertThrows(ReservationNotFoundException::class.java) {
            reservationService.deleteReservation(nonExistentId)
        }
    }



    /*************************
     PICK UP VEHICLE TESTS
     ************************/
    @Test
    fun `pickupVehicle successfully picks up reservation if valid`() {
        val existingRes = reservationRepository.findAll().first { it.status == ReservationStatus.CREATED }
        val vehicleId = existingRes.vehicle.id

        val updatedReservationDTO = reservationService.pickupVehicle(existingRes.id, vehicleId)

        Assertions.assertEquals(ReservationStatus.PICKED_UP, updatedReservationDTO.status)
    }

    @Test
    fun `pickupVehicle throws exception if reservation is not in CREATED state`() {
        val existingRes = reservationRepository.findAll().first { it.status != ReservationStatus.CREATED }
        val vehicleId = existingRes.vehicle.id

        Assertions.assertThrows(ReservationStatusException::class.java) {
            reservationService.pickupVehicle(existingRes.id, vehicleId)
        }
    }

    @Test
    fun `pickupVehicle throws exception if vehicleId does not match reservation vehicleId`() {
        val reservation = reservationRepository.findAll().first()
        val incorrectVehicleId = 9999L

        Assertions.assertThrows(VehicleMismatchException::class.java) {
            reservationService.pickupVehicle(reservation.id, incorrectVehicleId)
        }
    }




    /*************************
     RETURN VEHICLE TESTS
     ************************/
    @Test
    fun `returnVehicle successfully returns vehicle if valid`() {
        val existingRes = reservationRepository.findAll().first { it.status == ReservationStatus.PICKED_UP }
        val vehicleId = existingRes.vehicle.id
        val returnVehicleDTO =
            ReturnVehicleDTO(kilometersTravelled = 100, remainingFuel = 50.0)

        val updatedReservationDTO = reservationService.returnVehicle(existingRes.id, vehicleId, returnVehicleDTO)

        Assertions.assertEquals(ReservationStatus.RETURNED, updatedReservationDTO.status)
        Assertions.assertEquals(
            returnVehicleDTO.kilometersTravelled + existingRes.vehicle.kilometersTravelled,
            updatedReservationDTO.vehicle.kilometersTravelled
        )
        Assertions.assertEquals(returnVehicleDTO.remainingFuel, updatedReservationDTO.vehicle.remainingFuel)
        //Assertions.assertEquals(returnVehicleDTO.availability, updatedReservationDTO.vehicle.availability)
    }

    @Test
    fun `returnVehicle throws exception if reservation is not in PICKED_UP state`() {
        val existingRes = reservationRepository.findAll().first { it.status == ReservationStatus.CREATED }
        val vehicleId = existingRes.vehicle.id
        val returnVehicleDTO =
            ReturnVehicleDTO(kilometersTravelled = 100, remainingFuel = 50.0)

        Assertions.assertThrows(ReservationStatusException::class.java) {
            reservationService.returnVehicle(existingRes.id, vehicleId, returnVehicleDTO)
        }
    }

    @Test
    fun `returnVehicle throws exception if vehicleId does not match reservation vehicleId`() {
        val existingRes = reservationRepository.findAll().first { it.status == ReservationStatus.PICKED_UP }
        val incorrectVehicleId = 9999L
        val returnVehicleDTO =
            ReturnVehicleDTO(kilometersTravelled = 100, remainingFuel = 50.0)

        Assertions.assertThrows(VehicleMismatchException::class.java) {
            reservationService.returnVehicle(existingRes.id, incorrectVehicleId, returnVehicleDTO)
        }
    }


    /*************************
     CANCEL RESERVATION TESTS
     ************************/
    @Test
    fun `cancelReservation successfully cancels reservation if valid`() {
        val existingRes = reservationRepository.findAll().first { it.status == ReservationStatus.CREATED }
        val vehicleId = existingRes.vehicle.id

        val updatedReservationDTO = reservationService.cancelReservation(existingRes.id, vehicleId)

        Assertions.assertEquals(ReservationStatus.CANCELLED, updatedReservationDTO.status)
    }

    @Test
    fun `cancelReservation throws exception if reservation is not in CREATED state`() {
        val existingRes = reservationRepository.findAll().first { it.status != ReservationStatus.CREATED }
        val vehicleId = existingRes.vehicle.id

        Assertions.assertThrows(ReservationStatusException::class.java) {
            reservationService.cancelReservation(existingRes.id, vehicleId)
        }
    }

    @Test
    fun `cancelReservation throws exception if vehicleId does not match reservation vehicleId`() {
        val reservation = reservationRepository.findAll().first()
        val incorrectVehicleId = 9999L

        Assertions.assertThrows(VehicleMismatchException::class.java) {
            reservationService.cancelReservation(reservation.id, incorrectVehicleId)
        }
    }

}