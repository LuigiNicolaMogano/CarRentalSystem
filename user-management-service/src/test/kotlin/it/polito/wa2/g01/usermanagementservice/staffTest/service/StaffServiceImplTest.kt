package it.polito.wa2.g01.usermanagementservice.staffTest.service

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import it.polito.wa2.g01.usermanagementservice.controllers.NotAStaffException
import it.polito.wa2.g01.usermanagementservice.controllers.StaffEmailConflictException
import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO
import it.polito.wa2.g01.usermanagementservice.entities.EntityBase
import it.polito.wa2.g01.usermanagementservice.entities.Staff
import it.polito.wa2.g01.usermanagementservice.entities.User
import it.polito.wa2.g01.usermanagementservice.repositories.StaffRepository
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import it.polito.wa2.g01.usermanagementservice.services.StaffServiceImpl
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.Optional
import kotlin.test.assertFailsWith

class StaffServiceImplTest {

    private lateinit var staffRepository: StaffRepository
    private lateinit var userRepository: UserRepository
    private lateinit var service: StaffServiceImpl

    @BeforeEach
    fun setUp() {
        staffRepository = mockk()
        userRepository = mockk()
        service = StaffServiceImpl(staffRepository, userRepository)
    }

    @Test
    fun `createStaffUser should save and return new staff`() {
        val dto = StaffDTO(
            email = "staff@example.com",
            id = 100,
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            position = "Staff",
            hiredDate = LocalDate.of(2020, 1, 1)
        )

        every { staffRepository.findByEmail("staff@example.com") } returns null
        every { staffRepository.save(any()) } answers { firstArg() }

        val result = service.createStaffUser(dto)

        Assertions.assertEquals("staff@example.com", result.email)
        verify { staffRepository.save(any()) }
    }

    @Test
    fun `createStaffUser should throw exception if email already exists`() {
        val dto = StaffDTO(
            email = "duplicate@example.com",
            id = 100,
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            position = "Staff",
            hiredDate = LocalDate.of(2020, 1, 1)
        )
        every { staffRepository.findByEmail("duplicate@example.com") } returns mockk()

        assertFailsWith<StaffEmailConflictException> {
            service.createStaffUser(dto)
        }
    }

    @Test
    fun `updateStaffUser should update and return staff`() {
        val id = 1L
        val existingStaff = Staff(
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

        val dto = StaffDTO(
            email = "new@example.com",
            phone = "654321",
            birthDate = LocalDate.of(1995, 5, 5),
            firstName = "Jane",
            lastName = "Smith",
            position = "Senior",
            hiredDate = LocalDate.of(2021, 6, 6)
        )

        every { userRepository.findById(id) } returns Optional.of(existingStaff)
        every { staffRepository.findByEmail("new@example.com") } returns null
        every { staffRepository.save(any()) } answers { firstArg() }

        val result = service.updateStaffUser(id, dto)

        Assertions.assertEquals("new@example.com", result.email)
        Assertions.assertEquals("Jane", result.firstName)
        Assertions.assertEquals("Smith", result.lastName)
        Assertions.assertEquals("Senior", result.position)
    }

    @Test
    fun `updateStaffUser should throw NotAStaffException if user is not staff`() {
        val id = 2L
        val notStaff = mockk<User>()
        every { userRepository.findById(id) } returns Optional.of(notStaff)

        Assertions.assertThrows(NotAStaffException::class.java) {
            service.updateStaffUser(id, StaffDTO(email = "a@b.com", phone = "0000000000"))
        }
    }


    @Test
    fun `deleteStaffUser should remove staff`() {
        val id = 10L

        // Create a mock staff
        val staff = Staff(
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
        idField.set(staff, id)

        every { userRepository.findById(id) } returns Optional.of(staff)
        every { staffRepository.deleteById(id) } just Runs

        service.deleteStaffUser(id)

        verify(exactly = 1) { staffRepository.deleteById(id) }
    }
}