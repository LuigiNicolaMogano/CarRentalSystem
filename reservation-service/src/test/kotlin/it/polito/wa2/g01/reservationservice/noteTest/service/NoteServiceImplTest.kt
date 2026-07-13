package it.polito.wa2.g01.reservationservice.noteTest.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import it.polito.wa2.g01.reservationservice.controllers.VehicleNotFoundException
import it.polito.wa2.g01.reservationservice.dtos.NoteDTO
import it.polito.wa2.g01.reservationservice.entities.CarModel
import it.polito.wa2.g01.reservationservice.entities.Drivetrain
import it.polito.wa2.g01.reservationservice.entities.EngineType
import it.polito.wa2.g01.reservationservice.entities.Note
import it.polito.wa2.g01.reservationservice.entities.TransmissionType
import it.polito.wa2.g01.reservationservice.entities.Vehicle
import it.polito.wa2.g01.reservationservice.repositories.NoteRepository
import it.polito.wa2.g01.reservationservice.repositories.VehicleRepository
import it.polito.wa2.g01.reservationservice.services.NoteServiceImpl
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.Optional

open class NoteServiceImplTest {

    private lateinit var noteRepository: NoteRepository
    private lateinit var vehicleRepository: VehicleRepository
    private lateinit var service: NoteServiceImpl

    @BeforeEach
    fun setup() {
        noteRepository = mockk()
        vehicleRepository = mockk()
        service = NoteServiceImpl(noteRepository, vehicleRepository)
    }

    private fun mockVehicle(): Vehicle {
        val model = CarModel(
            id = 1L,
            brand = "Toyota",
            model = "Corolla",
            modelYear = 2021,
            description = "Good for family trips",
            image = "car-1.jpg",
            segment = "compact",
            doorNumber = 5,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "economy",
            engineType = EngineType.Hybrid,
            transmissionType = TransmissionType.Automatic,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = "Bluetooth",
            safetyFeatures = "ABS, Airbag",
            dailyPrice = 30.0
        )
        return Vehicle(
            id = 1L,
            licensePlate = "AB123CD",
            vin = "1HGCM82633A004352",
            kilometersTravelled = 5000,
            remainingFuel = 20.0,
            totalFuel = 40.0,
            model = model
        )
    }

    /*****************************
        CREATE NOTE TESTS
     ******************************/

    @Test
    @Transactional
    @Rollback
    open fun `createNote should save and return NoteDTO`() {
        val vehicle = mockVehicle()
        val noteDTO = NoteDTO(
            id = null,
            content = "Check oil level",
            author = "Mario",
            date = LocalDateTime.now()
        )

        every { vehicleRepository.findById(vehicle.id) } returns Optional.of(vehicle)
        every { noteRepository.save(any()) } answers { firstArg() }

        val result = service.createNote(vehicle.id, noteDTO)

        Assertions.assertEquals(noteDTO.content, result.content)
        Assertions.assertEquals(noteDTO.author, result.author)
        verify { noteRepository.save(any()) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `createNote should throw VehicleNotFoundException if vehicle not found`() {
        val noteDTO = NoteDTO(
            id = null,
            content = "Check tire pressure",
            author = "Gina",
            date = LocalDateTime.now()
        )

        every { vehicleRepository.findById(99L) } returns Optional.empty()

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            service.createNote(99L, noteDTO)
        }

        verify(exactly = 0) { noteRepository.save(any()) }
    }


    @Test
    @Transactional
    @Rollback
    open fun `createNote should handle extremely long content`() {
        val vehicle = mockVehicle()
        val longContent = "Check".repeat(1000)
        val noteDTO = NoteDTO(
            id = null,
            content = longContent,
            author = "Giulia",
            date = LocalDateTime.now()
        )

        every { vehicleRepository.findById(vehicle.id) } returns Optional.of(vehicle)
        every { noteRepository.save(any()) } answers { firstArg() }

        val result = service.createNote(vehicle.id, noteDTO)

        Assertions.assertEquals(longContent, result.content)
        Assertions.assertEquals("Giulia", result.author)
    }

    @Test
    @Transactional
    @Rollback
    open fun `createNote should handle concurrent creation of notes`() {
        val vehicle = mockVehicle()
        val noteDTO1 = NoteDTO(
            id = null,
            content = "Check oil level",
            author = "Mario",
            date = LocalDateTime.now()
        )
        val noteDTO2 = NoteDTO(
            id = null,
            content = "Check tire pressure",
            author = "Luca",
            date = LocalDateTime.now()
        )

        every { vehicleRepository.findById(vehicle.id) } returns Optional.of(vehicle)
        every { noteRepository.save(any()) } answers { firstArg() }

        val thread1 = Thread { service.createNote(vehicle.id, noteDTO1) }
        val thread2 = Thread { service.createNote(vehicle.id, noteDTO2) }

        thread1.start()
        thread2.start()
        thread1.join()
        thread2.join()

        verify(exactly = 2) { noteRepository.save(any()) }
    }

    @Test
    @Transactional
    @Rollback
    open fun `createNote should throw RuntimeException on repository failure`() {
        val vehicle = mockVehicle()
        val noteDTO = NoteDTO(
            id = null,
            content = "Check oil level",
            author = "Mario",
            date = LocalDateTime.now()
        )

        every { vehicleRepository.findById(vehicle.id) } returns Optional.of(vehicle)
        every { noteRepository.save(any()) } throws RuntimeException("Database error")

        val exception = assertThrows<RuntimeException> {
            service.createNote(vehicle.id, noteDTO)
        }
        Assertions.assertEquals("Database error", exception.message)
    }



    /*****************************
        GET ALL NOTES TESTS
     ******************************/

    @Test
    @Transactional
    @Rollback
    open fun `getAllNotesByVehicleId should return a page of notes`() {
        val vehicleId = 1L
        val pageable = PageRequest.of(0, 10)
        val note = Note(
            id = 1L,
            content = "Clean the interior",
            author = "Luca",
            date = LocalDateTime.now(),
            vehicle = mockVehicle()
        )

        every { vehicleRepository.existsById(vehicleId) } returns true
        every {
            noteRepository.findNotesByFilters(vehicleId, null, null, pageable)
        } returns PageImpl(listOf(note))

        val result = service.getAllNotesByVehicleId(vehicleId, null, null, pageable)

        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertEquals("Luca", result.content[0].author)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllNotesByVehicleId should throw VehicleNotFoundException if vehicle does not exist`() {
        val pageable = PageRequest.of(0, 10)
        every { vehicleRepository.existsById(99L) } returns false

        Assertions.assertThrows(VehicleNotFoundException::class.java) {
            service.getAllNotesByVehicleId(99L, null, null, pageable)
        }

        verify(exactly = 0) { noteRepository.findNotesByFilters(any(), any(), any(), any()) }
    }


    @Test
    @Transactional
    @Rollback
    open fun `getAllNotesByVehicleId should return filtered notes by author and startDate`() {
        val vehicleId = 1L
        val pageable = PageRequest.of(0, 10)
        val startDate = LocalDateTime.now().minusDays(1)
        val note = Note(
            id = 3L,
            content = "Engine noise",
            author = "Paolo",
            date = LocalDateTime.now(),
            vehicle = mockVehicle()
        )

        every { vehicleRepository.existsById(vehicleId) } returns true
        every {
            noteRepository.findNotesByFilters(vehicleId, "Paolo", startDate, pageable)
        } returns PageImpl(listOf(note))

        val result = service.getAllNotesByVehicleId(vehicleId, "Paolo", startDate, pageable)

        Assertions.assertEquals(1, result.totalElements)
        Assertions.assertTrue(result.content[0].date.isAfter(startDate))
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllNotesByVehicleId should return notes ordered by date descending`() {
        val vehicleId = 1L
        val pageable = PageRequest.of(0, 10)
        val older = Note(1L, "Note 1", "A", LocalDateTime.now().minusDays(2), mockVehicle())
        val newer = Note(2L, "Note 2", "B", LocalDateTime.now(), mockVehicle())

        every { vehicleRepository.existsById(vehicleId) } returns true
        every { noteRepository.findNotesByFilters(vehicleId, null, null, pageable) } returns PageImpl(
            listOf(
                newer,
                older
            )
        )

        val result = service.getAllNotesByVehicleId(vehicleId, null, null, pageable)

        Assertions.assertEquals("Note 2", result.content[0].content)
    }

    @Test
    @Transactional
    @Rollback
    open fun `getAllNotesByVehicleId should return empty page for page number out of bounds`() {
        val vehicleId = 1L
        val pageable = PageRequest.of(10, 10) // Page 10 which is likely out of bounds

        every { vehicleRepository.existsById(vehicleId) } returns true
        every { noteRepository.findNotesByFilters(vehicleId, null, null, pageable) } returns PageImpl(emptyList())

        val result = service.getAllNotesByVehicleId(vehicleId, null, null, pageable)

        Assertions.assertTrue(result.isEmpty)
        Assertions.assertEquals(0, result.totalElements)
    }
}