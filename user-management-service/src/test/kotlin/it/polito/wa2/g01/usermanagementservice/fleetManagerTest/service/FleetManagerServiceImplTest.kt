package it.polito.wa2.g01.usermanagementservice.fleetManagerTest.service

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import it.polito.wa2.g01.usermanagementservice.controllers.FleetManagerEmailConflictException
import it.polito.wa2.g01.usermanagementservice.controllers.NotAFleetManagerException
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import it.polito.wa2.g01.usermanagementservice.entities.EntityBase
import it.polito.wa2.g01.usermanagementservice.entities.FleetManager
import it.polito.wa2.g01.usermanagementservice.entities.User
import it.polito.wa2.g01.usermanagementservice.repositories.FleetManagerRepository
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import it.polito.wa2.g01.usermanagementservice.services.FleetManagerServiceImpl
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.Optional
import kotlin.test.assertFailsWith

class FleetManagerServiceImplTest {

    private lateinit var fleetManagerRepository: FleetManagerRepository
    private lateinit var userRepository: UserRepository
    private lateinit var service: FleetManagerServiceImpl

    @BeforeEach
    fun setUp() {
        fleetManagerRepository = mockk()
        userRepository = mockk()
        service = FleetManagerServiceImpl(fleetManagerRepository, userRepository)
    }

    @Test
    fun `createFleetManager should save and return new fleetManager`() {
        val dto = FleetManagerDTO(
            email = "fleetManager@example.com",
            id = 100,
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            position = "fleetManager",
            hiredDate = LocalDate.of(2020, 1, 1)
        )

        every { fleetManagerRepository.findByEmail("fleetManager@example.com") } returns null
        every { fleetManagerRepository.save(any()) } answers { firstArg() }

        val result = service.createFleetManager(dto)

        Assertions.assertEquals("fleetManager@example.com", result.email)
        verify { fleetManagerRepository.save(any()) }
    }

    @Test
    fun `createFleetManager should throw exception if email already exists`() {
        val dto = FleetManagerDTO(
            email = "duplicate@example.com",
            id = 100,
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            position = "fleetManager",
            hiredDate = LocalDate.of(2020, 1, 1)
        )
        every { fleetManagerRepository.findByEmail("duplicate@example.com") } returns mockk()

        assertFailsWith<FleetManagerEmailConflictException> {
            service.createFleetManager(dto)
        }
    }

    @Test
    fun `updateFleetManager should update and return fleetManager`() {
        val id = 1L
        val existingStaff = FleetManager(
            email = "old@example.com",
            phone = "123456",
            birthDate = LocalDate.of(1990, 1, 1),
            firstName = "John",
            lastName = "Doe",
            position = "Junior",
            hiredDate = LocalDate.of(2020, 1, 1)
        )
        val idField = EntityBase::class.java.getDeclaredField("id")
        idField.isAccessible = true
        idField.set(existingStaff, id)

        val dto = FleetManagerDTO(
            email = "new@example.com",
            phone = "654321",
            birthDate = LocalDate.of(1995, 5, 5),
            firstName = "Jane",
            lastName = "Smith",
            position = "Senior",
            hiredDate = LocalDate.of(2021, 6, 6)
        )

        every { userRepository.findById(id) } returns Optional.of(existingStaff)
        every { fleetManagerRepository.findByEmail("new@example.com") } returns null
        every { fleetManagerRepository.save(any()) } answers { firstArg() }

        val result = service.updateFleetManager(id, dto)

        Assertions.assertEquals("new@example.com", result.email)
        Assertions.assertEquals("Jane", result.firstName)
        Assertions.assertEquals("Smith", result.lastName)
        Assertions.assertEquals("Senior", result.position)
    }

    @Test
    fun `updateFleetManager should throw NotAFleetManagerException if user is not fleetManager`() {
        val id = 2L
        val notFleetManager= mockk<User>()
        every { userRepository.findById(id) } returns Optional.of(notFleetManager)

        Assertions.assertThrows(NotAFleetManagerException::class.java) {
            service.updateFleetManager(id, FleetManagerDTO(email = "a@b.com", phone = "0000000000"))
        }
    }


    @Test
    fun `deleteFleetManager should remove FleetManager`() {
        val id = 10L

        // Create a mock FleetManager
        val fleetManager= FleetManager(
            email = "a@b.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            position = "Staff",
            hiredDate = LocalDate.of(2020, 1, 1)
        )

        // force the id to be set
        val idField = EntityBase::class.java.getDeclaredField("id")
        idField.isAccessible = true
        idField.set(fleetManager, id)

        every { userRepository.findById(id) } returns Optional.of(fleetManager)
        every { fleetManagerRepository.deleteById(id) } just Runs

        service.deleteFleetManager(id)

        verify(exactly = 1) { fleetManagerRepository.deleteById(id) }
    }
}