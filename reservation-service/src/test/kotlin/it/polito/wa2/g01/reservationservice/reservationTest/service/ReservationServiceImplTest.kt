package it.polito.wa2.g01.reservationservice.reservationTest.service

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import it.polito.wa2.g01.reservationservice.controllers.CustomerNotEligibleException
import it.polito.wa2.g01.reservationservice.controllers.ReservationNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.ReservationStatusException
import it.polito.wa2.g01.reservationservice.controllers.VehicleMismatchException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotAvailableException
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.controllers.VehicleStatusException
import it.polito.wa2.g01.reservationservice.dtos.ReservationCreateDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationDTO
import it.polito.wa2.g01.reservationservice.dtos.ReservationUpdateDTO
import it.polito.wa2.g01.reservationservice.dtos.ReturnVehicleDTO
import it.polito.wa2.g01.reservationservice.dtos.VehicleDTO
import it.polito.wa2.g01.reservationservice.dtos.toDTO
import it.polito.wa2.g01.reservationservice.entities.*
import it.polito.wa2.g01.reservationservice.repositories.ReservationRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.ReservationServiceImpl
import it.polito.wa2.g01.reservationservice.services.UserManagementService
import it.polito.wa2.g01.reservationservice.services.VehicleService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.Optional

open class ReservationServiceImplTest {

    private lateinit var reservationRepository: ReservationRepository
    private lateinit var vehicleRepository: VehicleRepository
    private lateinit var userManagementService: UserManagementService
    private lateinit var reservationService: ReservationServiceImpl
    private lateinit var vehicleService: VehicleService

    private lateinit var carModel: CarModel
    private lateinit var vehicle: Vehicle
    private lateinit var vehicleDTO: VehicleDTO
    private lateinit var reservation: Reservation
    private lateinit var reservationDTO: ReservationDTO

    @BeforeEach
    fun setup() {
        reservationRepository = mockk()
        vehicleRepository = mockk()
        userManagementService = mockk()
        vehicleService = mockk()
        reservationService = ReservationServiceImpl(reservationRepository, vehicleRepository, vehicleService,userManagementService)

        carModel = CarModel(
            id = 1L,
            brand = "Tesla",
            model = "Model S",
            modelYear = 2023,
            description = "Electric luxury sedan",
            image = "car-1.jpg",
            segment = "E",
            doorNumber = 4,
            seatingCapacity = 5,
            luggageCapacity = 500,
            category = "Sedan",
            engineType = EngineType.Electric,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = 0,
            airConditioning = true,
            infotainmentOptions = "Premium audio",
            safetyFeatures = "AutoPilot",
            dailyPrice = 149.99
        )

        vehicle = Vehicle(
            id = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )

        vehicleDTO = vehicle.toDTO()

        reservation = Reservation(
            id = 1L,
            customerId = 100L,
            vehicle = vehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        reservationDTO = reservation.toDTO()
    }


    /*****************************
        GET ALL RESERVATIONS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getAllReservations returns filtered reservations`() {
        val pageable = PageRequest.of(0, 10)
        val expectedPage = PageImpl(listOf(reservation))

        every {
            reservationRepository.findAllByFilters(
                vehicleId = 1L,
                status = ReservationStatus.CREATED,
                startDate = any(),
                endDate = any(),
                pageable = pageable
            )
        } returns expectedPage

        val result = reservationService.getAllReservations(
            vehicleId = 1L,
            status = ReservationStatus.CREATED,
            startDate = LocalDateTime.of(2025, 4, 30, 0, 0),
            endDate = LocalDateTime.of(2025, 5, 10, 0, 0),
            pageable = pageable
        )

        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(reservation.customerId, result.content.first().customerId)
        Assertions.assertEquals(vehicle.id, result.content.first().vehicle.id)
        Assertions.assertEquals(ReservationStatus.CREATED, result.content.first().status)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllReservations works when optional filters are null`() {
        val pageable = PageRequest.of(0, 5)
        val expectedPage = PageImpl(listOf(reservation))

        every {
            reservationRepository.findAllByFilters(
                vehicleId = null,
                status = null,
                startDate = null,
                endDate = null,
                pageable = pageable
            )
        } returns expectedPage

        val result = reservationService.getAllReservations(
            vehicleId = null,
            status = null,
            startDate = null,
            endDate = null,
            pageable = pageable
        )

        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(reservation.vehicle.id, result.content.first().vehicle.id)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllReservations returns empty when no reservations match`() {
        val pageable = PageRequest.of(0, 10)
        val emptyPage: Page<Reservation> = PageImpl(emptyList())

        every {
            reservationRepository.findAllByFilters(
                vehicleId = 999L,
                status = ReservationStatus.CANCELLED,
                startDate = any(),
                endDate = any(),
                pageable = pageable
            )
        } returns emptyPage

        val result = reservationService.getAllReservations(
            vehicleId = 999L,
            status = ReservationStatus.CANCELLED,
            startDate = LocalDateTime.now().minusDays(1),
            endDate = LocalDateTime.now().plusDays(1),
            pageable = pageable
        )

        Assertions.assertTrue(result.isEmpty)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllReservations throws exception when repository fails`() {
        val pageable = PageRequest.of(0, 10)

        every {
            reservationRepository.findAllByFilters(any(), any(), any(), any(), any())
        } throws RuntimeException("Database error")

        val exception = assertThrows<RuntimeException> {
            reservationService.getAllReservations(
                vehicleId = 1L,
                status = ReservationStatus.CREATED,
                startDate = LocalDateTime.now().minusDays(1),
                endDate = LocalDateTime.now().plusDays(1),
                pageable = pageable
            )
        }

        Assertions.assertEquals("Database error", exception.message)
    }


    /*****************************
        GET RESERVATION BY ID
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getReservationById returns reservation when found`() {
        val reservationId = 1L

        every { reservationRepository.findById(reservationId) } returns Optional.of(reservation)

        val result = reservationService.getReservationById(reservationId)

        Assertions.assertEquals(reservation.id, result.id)
        Assertions.assertEquals(reservation.status, result.status)
        Assertions.assertEquals(reservation.vehicle.id, result.vehicle.id)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getReservationById throws ReservationNotFoundException when not found`() {
        val reservationId = 99L

        every { reservationRepository.findById(reservationId) } returns Optional.empty()

        val exception = assertThrows<ReservationNotFoundException> {
            reservationService.getReservationById(reservationId)
        }

        Assertions.assertEquals("Reservation with ID $reservationId not found", exception.message)
    }


    /*****************************
        GET RESERVATIONS BY CUSTOMER ID
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `getReservationsByCustomerId returns a page of reservations`() {
        val customerId = 10L
        val pageable = PageRequest.of(0, 10)
        val reservations = listOf(reservation)
        val page: Page<Reservation> = PageImpl(reservations, pageable, reservations.size.toLong())

        every { reservationRepository.findByCustomerId(customerId, pageable) } returns page

        val result = reservationService.getReservationsByCustomerId(customerId, pageable)

        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals(reservation.id, result.content.first().id)
        Assertions.assertEquals(reservation.customerId, result.content.first().customerId)
        Assertions.assertEquals(reservation.status, result.content.first().status)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getReservationsByCustomerId returns empty page when no reservations exist`() {
        val customerId = 999L
        val pageable = PageRequest.of(0, 10)
        val emptyPage: Page<Reservation> = PageImpl(emptyList(), pageable, 0)

        every { reservationRepository.findByCustomerId(customerId, pageable) } returns emptyPage

        val result = reservationService.getReservationsByCustomerId(customerId, pageable)

        Assertions.assertTrue(result.isEmpty)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getReservationsByCustomerId returns multiple reservations`() {
        val customerId = 10L
        val pageable = PageRequest.of(0, 10)

        val reservation1 = Reservation(
            id = 1L,
            customerId = customerId,
            vehicle = vehicle,
            startDate = LocalDateTime.of(2025, 4, 30, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 2, 10, 0),
            status = ReservationStatus.CREATED,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        val reservation2 = Reservation(
            id = 2L,
            customerId = customerId,
            vehicle = vehicle,
            startDate = LocalDateTime.of(2025, 5, 3, 9, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 9, 0),
            status = ReservationStatus.CREATED,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        val page: Page<Reservation> = PageImpl(listOf(reservation1, reservation2), pageable, 2)

        every { reservationRepository.findByCustomerId(customerId, pageable) } returns page

        val result = reservationService.getReservationsByCustomerId(customerId, pageable)

        Assertions.assertEquals(2, result.totalElements)
        Assertions.assertEquals(2, result.content.size)
        Assertions.assertEquals(1L, result.content[0].id)
        Assertions.assertEquals(2L, result.content[1].id)
    }


    /*****************************
        CREATE RESERVATION
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `createReservation should succeed when all conditions are met`() {
        val reservationDTO = ReservationCreateDTO(
            customerId = 10L,
            vehicleId = vehicle.id,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 3, 10, 0),
        )
        val pageable = PageRequest.of(0, 10)
        val vehicles = listOf(vehicle)
        val page: Page<Vehicle> = PageImpl(vehicles, pageable, vehicles.size.toLong())

        every { vehicleRepository.findById(vehicle.id) } returns Optional.of(vehicle)
        every { userManagementService.isCustomerEligible(reservationDTO.customerId) } returns true
        every {
            vehicleRepository.findAvailableVehicles(
                reservationDTO.startDate,
                reservationDTO.endDate,
                Pageable.unpaged()
            )
        } returns page
        every { reservationRepository.save(any()) } answers { firstArg() as Reservation }

        val result = reservationService.createReservation(reservationDTO)

        Assertions.assertEquals(reservationDTO.customerId, result.customerId)
        Assertions.assertEquals(reservationDTO.vehicleId, result.vehicle.id)
        Assertions.assertEquals(reservationDTO.startDate, result.startDate)
        Assertions.assertEquals(reservationDTO.endDate, result.endDate)
        Assertions.assertEquals(ReservationStatus.CREATED, result.status)
        verify(exactly = 1) { reservationRepository.save(any()) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `createReservation throws VehicleNotFoundException if vehicle doesn't exist`() {
        val dto = ReservationCreateDTO(
            customerId = 10L,
            vehicleId = 999L,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1)
        )

        every { vehicleRepository.findById(dto.vehicleId) } returns Optional.empty()

        assertThrows<VehicleNotFoundException> {
            reservationService.createReservation(dto)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `createReservation throws CustomerNotEligibleException if customer is not eligible`() {
        val dto = ReservationCreateDTO(
            customerId = 10L,
            vehicleId = vehicle.id,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1)
        )

        every { vehicleRepository.findById(dto.vehicleId) } returns Optional.of(vehicle)
        every { userManagementService.isCustomerEligible(dto.customerId) } returns false

        assertThrows<CustomerNotEligibleException> {
            reservationService.createReservation(dto)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `createReservation throws VehicleNotAvailableException if vehicle is not available`() {
        val dto = ReservationCreateDTO(
            customerId = 10L,
            vehicleId = vehicle.id,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1)
        )
        val pageable = PageRequest.of(0, 10)
        val emptyPage: Page<Vehicle> = PageImpl(emptyList(), pageable, 0)

        every { vehicleRepository.findById(dto.vehicleId) } returns Optional.of(vehicle)
        every { userManagementService.isCustomerEligible(dto.customerId) } returns true
        every { vehicleRepository.findAvailableVehicles(dto.startDate, dto.endDate, Pageable.unpaged()) } returns emptyPage

        assertThrows<VehicleNotAvailableException> {
            reservationService.createReservation(dto)
        }
    }

    /*****************************
        UPDATE RESERVATION
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `updateReservation should update reservation when status is CREATED and vehicle is available`() {
        val reservationId = 1L
        val existingReservation = reservation

        val updateDTO = ReservationUpdateDTO(
            startDate = LocalDateTime.of(2025, 5, 2, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 4, 10, 0)
        )

        val pageable = PageRequest.of(0, 10)
        val vehicles = listOf(vehicle)
        val page: Page<Vehicle> = PageImpl(vehicles, pageable, vehicles.size.toLong())

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every {
            vehicleRepository.findAvailableVehicles(
                updateDTO.startDate,
                updateDTO.endDate,
                Pageable.unpaged(),
                existingReservation.customerId
            )
        } returns page
        every { reservationRepository.save(any()) } answers { firstArg() as Reservation }

        val result = reservationService.updateReservation(reservationId, updateDTO)

        Assertions.assertEquals(updateDTO.startDate, result.startDate)
        Assertions.assertEquals(updateDTO.endDate, result.endDate)
        Assertions.assertEquals(existingReservation.vehicle.id, result.vehicle.id)
        Assertions.assertEquals(existingReservation.customerId, result.customerId)
        Assertions.assertEquals(ReservationStatus.CREATED, result.status)
        verify(exactly = 1) { reservationRepository.save(any()) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateReservation throws ReservationNotFoundException when reservation does not exist`() {
        val reservationId = 999L
        val updateDTO = ReservationUpdateDTO(
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1)
        )

        every { reservationRepository.findById(reservationId) } returns Optional.empty()

        assertThrows<ReservationNotFoundException> {
            reservationService.updateReservation(reservationId, updateDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateReservation throws ReservationStatusException when status is not CREATED`() {
        val reservationId = 1L
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = vehicle,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1),
            status = ReservationStatus.PICKED_UP
        )

        val updateDTO = ReservationUpdateDTO(
            startDate = LocalDateTime.now().plusDays(2),
            endDate = LocalDateTime.now().plusDays(3)
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)

        assertThrows<ReservationStatusException> {
            reservationService.updateReservation(reservationId, updateDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `updateReservation throws VehicleNotAvailableException when vehicle is not available`() {
        val reservationId = 1L
        val existingReservation = reservation
        val updateDTO = ReservationUpdateDTO(
            startDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 7, 10, 0)
        )

        val pageable = PageRequest.of(0, 10)
        val emptyPage: Page<Vehicle> = PageImpl(emptyList(), pageable, 0)

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every {
            vehicleRepository.findAvailableVehicles(
                updateDTO.startDate,
                updateDTO.endDate,
                Pageable.unpaged(),
                existingReservation.customerId
            )
        } returns emptyPage

        assertThrows<VehicleNotAvailableException> {
            reservationService.updateReservation(reservationId, updateDTO)
        }
    }



    /*****************************
        DELETE RESERVATION TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `deleteReservation should delete reservation when it exists`() {
        val reservationId = 1L

        every { reservationRepository.existsById(reservationId) } returns true
        every { reservationRepository.deleteById(reservationId) } just Runs

        reservationService.deleteReservation(reservationId)

        verify { reservationRepository.deleteById(reservationId) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `deleteReservation should throw ReservationNotFoundException when reservation does not exist`() {
        val reservationId = 999L

        every { reservationRepository.existsById(reservationId) } returns false

        assertThrows<ReservationNotFoundException> {
            reservationService.deleteReservation(reservationId)
        }
    }


    /*****************************
        PICK UP VEHICLE TESTS
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `pickupVehicle should succeed when reservation is in CREATED state and vehicle IDs match`() {
        val reservationId = 1L
        val rentedVehicle = Vehicle(
            id = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = rentedVehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { reservationRepository.save(any()) } answers { firstArg() as Reservation }

        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        val result = reservationService.pickupVehicle(reservationId, rentedVehicle.id)

        Assertions.assertEquals(ReservationStatus.PICKED_UP, result.status)
        Assertions.assertEquals(rentedVehicle.id, result.vehicle.id)
    }

    @Test
    @Transactional
    @Rollback
    open fun `pickupVehicle throws ReservationNotFoundException if reservation doesn't exist`() {
        val reservationId = 999L
        val vehicleId = 1L

        every { reservationRepository.findById(reservationId) } returns Optional.empty()

        every { vehicleService.getCurrentStatus(vehicleId) } returns VehicleStatus.RENTED

        assertThrows<ReservationNotFoundException> {
            reservationService.pickupVehicle(reservationId, vehicleId)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `pickupVehicle throws ReservationStatusException if reservation is not in CREATED state`() {
        val reservationId = 1L
        val rentedVehicle = Vehicle(
            id = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = rentedVehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.PICKED_UP
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        assertThrows<ReservationStatusException> {
            reservationService.pickupVehicle(reservationId, rentedVehicle.id)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `pickupVehicle throws VehicleMismatchException if vehicle ID doesn't match`() {
        val reservationId = 1L
        val vehicleId = 20L
        val existingReservation = reservation

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(vehicleId) } returns VehicleStatus.RENTED

        assertThrows<VehicleMismatchException> {
            reservationService.pickupVehicle(reservationId, vehicleId)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `pickupVehicle throws VehicleStatusException if vehicle is not in RENTED state`() {
        val reservationId = 1L
        val vehicleId = vehicle.id
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = Vehicle(
                id = vehicle.id,
                licensePlate = vehicle.licensePlate,
                vin = vehicle.vin,
                kilometersTravelled = vehicle.kilometersTravelled,
                remainingFuel = vehicle.remainingFuel,
                totalFuel = vehicle.totalFuel,
                model = vehicle.model
            ), // Vehicle not in RENTED state
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.AVAILABLE

        assertThrows<VehicleStatusException> {
            reservationService.pickupVehicle(reservationId, vehicleId)
        }
    }



    /*****************************
        RETURN VEHICLE
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `returnVehicle should succeed when reservation is in PICKED_UP state and vehicle IDs match`() {
        val reservationId = 1L
        val vehicleId = 1L
        val returnVehicleDTO = ReturnVehicleDTO(
            kilometersTravelled = 500,
            remainingFuel = 30.0
        )

        val rentedVehicle = Vehicle(
            id = vehicleId,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = rentedVehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.PICKED_UP
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleRepository.save(any()) } answers { firstArg() as Vehicle }
        every { reservationRepository.save(any()) } answers { firstArg() as Reservation }
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        val result = reservationService.returnVehicle(reservationId, vehicleId, returnVehicleDTO)

        Assertions.assertEquals(ReservationStatus.RETURNED, result.status)
        Assertions.assertEquals(vehicleId, result.vehicle.id)
    }

    @Test
    @Transactional
    @Rollback
    open fun `returnVehicle throws ReservationNotFoundException if reservation doesn't exist`() {
        val reservationId = 999L
        val vehicleId = 1L
        val returnVehicleDTO =
            ReturnVehicleDTO(kilometersTravelled = 500, remainingFuel = 30.0)

        every { reservationRepository.findById(reservationId) } returns Optional.empty()
        every { vehicleService.getCurrentStatus(vehicleId) } returns VehicleStatus.RENTED

        assertThrows<ReservationNotFoundException> {
            reservationService.returnVehicle(reservationId, vehicleId, returnVehicleDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `returnVehicle throws ReservationStatusException if reservation is not in PICKED_UP state`() {
        val reservationId = 1L
        val vehicleId = 1L
        val returnVehicleDTO =
            ReturnVehicleDTO(kilometersTravelled = 500, remainingFuel = 30.0)

        val rentedVehicle = Vehicle(
            id = vehicleId,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = rentedVehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        assertThrows<ReservationStatusException> {
            reservationService.returnVehicle(reservationId, vehicleId, returnVehicleDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `returnVehicle throws VehicleMismatchException if vehicle ID doesn't match`() {
        val reservationId = 1L
        val vehicleId = 20L
        val returnVehicleDTO =
            ReturnVehicleDTO(kilometersTravelled = 500, remainingFuel = 30.0)

        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = vehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.PICKED_UP
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        assertThrows<VehicleMismatchException> {
            reservationService.returnVehicle(reservationId, vehicleId, returnVehicleDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `returnVehicle throws VehicleStatusException if vehicle is not in RENTED state`() {
        val reservationId = 1L
        val vehicleId = 1L
        val returnVehicleDTO = ReturnVehicleDTO(
            kilometersTravelled = 500,
            remainingFuel = 30.0
        )

        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = vehicle, // Vehicle not in RENTED state
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.PICKED_UP
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.AVAILABLE

        assertThrows<VehicleStatusException> {
            reservationService.returnVehicle(reservationId, vehicleId, returnVehicleDTO)
        }
    }


    /*****************************
        CANCEL RESERVATION
     ******************************/
    @Test
    @Transactional
    @Rollback
    open fun `cancelReservation should succeed when reservation is in CREATED state and vehicle IDs match`() {
        val reservationId = 1L
        val vehicleId = 1L

        val rentedVehicle = Vehicle(
            id = vehicleId,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = rentedVehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { reservationRepository.save(any()) } answers { firstArg() as Reservation }
        every { vehicleRepository.save(any()) } answers { firstArg() as Vehicle }
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        val result = reservationService.cancelReservation(reservationId, vehicleId)

        Assertions.assertEquals(ReservationStatus.CANCELLED, result.status)
        Assertions.assertEquals(vehicleId, result.vehicle.id)
    }

    @Test
    @Transactional
    @Rollback
    open fun `cancelReservation throws ReservationNotFoundException if reservation doesn't exist`() {
        val reservationId = 999L
        val vehicleId = 1L

        every { reservationRepository.findById(reservationId) } returns Optional.empty()
        every { vehicleService.getCurrentStatus(vehicleId) } returns VehicleStatus.RENTED

        assertThrows<ReservationNotFoundException> {
            reservationService.cancelReservation(reservationId, vehicleId)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `cancelReservation throws ReservationStatusException if reservation is not in CREATED state`() {
        val reservationId = 1L
        val vehicleId = 1L

        val rentedVehicle = Vehicle(
            id = vehicleId,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            kilometersTravelled = 10000,
            remainingFuel = 50.0,
            totalFuel = 100.0,
            model = carModel
        )
        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = rentedVehicle,
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.PICKED_UP
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        assertThrows<ReservationStatusException> {
            reservationService.cancelReservation(reservationId, vehicleId)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `cancelReservation throws VehicleMismatchException if vehicle ID doesn't match`() {
        val reservationId = 1L
        val vehicleId = 20L

        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = vehicle, // vehicle.id != 20L
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.RENTED

        assertThrows<VehicleMismatchException> {
            reservationService.cancelReservation(reservationId, vehicleId)
        }
    }

    @Test
    @Transactional
    @Rollback
    open fun `cancelReservation throws VehicleStatusException if vehicle is not in RENTED state`() {
        val reservationId = 1L
        val vehicleId = 1L

        val existingReservation = Reservation(
            id = reservationId,
            customerId = 10L,
            vehicle = vehicle, // vehicle.availability != RENTED
            startDate = LocalDateTime.of(2025, 5, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 5, 5, 10, 0),
            status = ReservationStatus.CREATED
        )

        every { reservationRepository.findById(reservationId) } returns Optional.of(existingReservation)
        every { vehicleService.getCurrentStatus(existingReservation.vehicle.id) } returns VehicleStatus.AVAILABLE

        assertThrows<VehicleStatusException> {
            reservationService.cancelReservation(reservationId, vehicleId)
        }
    }

}