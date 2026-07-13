package it.polito.wa2.g01.reservationservice.noteTest.service

import it.polito.wa2.g01.reservationservice.IntegrationTest
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.Note
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.repositories.CarModelRepository
import it.polito.wa2.g01.reservationservice.repositories.NoteRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.NoteService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@TestPropertySource(properties = ["spring.flyway.enabled=false", "spring.sql.init.mode=never"])
class NoteServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var noteService: NoteService

    @Autowired
    private lateinit var noteRepository: NoteRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    private lateinit var vehicle: Vehicle
    private lateinit var savedModel: CarModel

    @BeforeEach
    fun setup() {
        noteRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()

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

        vehicle = vehicleRepository.save(
            Vehicle(
                licensePlate = "NOTE123",
                vin = "5YJSA1E26FF101XXX",
                kilometersTravelled = 15000,
                remainingFuel = 100.0,
                totalFuel = 100.0,
                model = savedModel
            )
        )

        noteRepository.saveAll(
            listOf(
                Note(
                    content = "Oil change scheduled",
                    author = "Mechanic A",
                    date = LocalDateTime.of(2025, 5, 1, 10, 0),
                    vehicle = vehicle
                ),
                Note(
                    content = "Brake inspection completed",
                    author = "Mechanic B",
                    date = LocalDateTime.of(2025, 4, 20, 15, 30),
                    vehicle = vehicle
                )
            )
        )
    }

    /************************************
    GET ALL NOTES TESTS
     *****************************/
    @Test
    @Transactional
    @Rollback
    fun `getAllNotesByVehicleId returns all notes for vehicle`() {
        val page = noteService.getAllNotesByVehicleId(
            vehicleId = vehicle.id,
            author = null,
            startDate = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(2, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllNotesByVehicleId with author filter returns matching entries`() {
        val page = noteService.getAllNotesByVehicleId(
            vehicleId = vehicle.id,
            author = "Mechanic A",
            startDate = null,
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(1, page.totalElements)
        Assertions.assertEquals("Mechanic A", page.content.first().author)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllNotesByVehicleId with date range filter returns matching notes`() {
        val page = noteService.getAllNotesByVehicleId(
            vehicleId = vehicle.id,
            author = null,
            startDate = LocalDateTime.of(2025, 4, 1, 0, 0),
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(2, page.totalElements)
    }

    @Test
    @Transactional
    @Rollback
    fun `getAllNotesByVehicleId with no match returns empty page`() {
        val page = noteService.getAllNotesByVehicleId(
            vehicleId = vehicle.id,
            author = null,
            startDate = LocalDateTime.of(2030, 1, 1, 0, 0),
            pageable = PageRequest.of(0, 10)
        )

        Assertions.assertEquals(0, page.totalElements)
    }



    /************************************
    CREATE NOTE TESTS
     *****************************/
    @Test
    @Transactional
    @Rollback
    fun `createNote successfully creates a new note for vehicle`() {
        val dto = NoteDTO(
            id = null,
            content = "Scheduled tire replacement",
            author = "Mechanic C",
            date = LocalDateTime.of(2025, 6, 1, 9, 0)
        )

        val result = noteService.createNote(vehicle.id, dto)

        Assertions.assertNotNull(result.id)
        Assertions.assertEquals(dto.content, result.content)
        Assertions.assertEquals(dto.author, result.author)
        Assertions.assertEquals(dto.date, result.date)

        Assertions.assertEquals(3, noteRepository.count())
    }

    @Test
    @Transactional
    @Rollback
    fun `createNote throws VehicleNotFoundException if vehicle does not exist`() {
        val dto = NoteDTO(
            id = null,
            content = "Scheduled oil change",
            author = "Mechanic D",
            date = LocalDateTime.of(2025, 6, 1, 9, 0)
        )

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            noteService.createNote(9999L, dto)
        }
    }

}