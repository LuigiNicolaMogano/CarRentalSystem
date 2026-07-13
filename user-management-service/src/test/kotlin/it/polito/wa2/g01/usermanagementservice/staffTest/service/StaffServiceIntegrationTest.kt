package it.polito.wa2.g01.usermanagementservice.staffTest.service

import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.controllers.StaffEmailConflictException
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO
import it.polito.wa2.g01.usermanagementservice.services.StaffService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@Transactional
@Rollback
class StaffServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var staffService: StaffService

    @Test
    fun `create a staff user successfully`() {
        val dto = StaffDTO(
            email = "staff50@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )

        val saved = staffService.createStaffUser(dto)

        Assertions.assertNotNull(saved.id)
        Assertions.assertEquals("staff50@example.com", saved.email)
        Assertions.assertEquals("Developer", saved.position)
        Assertions.assertEquals(LocalDate.of(2020, 5, 15), saved.hiredDate)
    }

    @Test
    fun `update an existing staff user`() {
        // Create first
        val dto = StaffDTO(
            email = "update3@example.com",
            phone = "1122334455",
            birthDate = LocalDate.of(1990, 3, 25),
            firstName = "Alice",
            lastName = "Smith",
            position = "Manager",
            hiredDate = LocalDate.of(2018, 11, 1)
        )
        val saved = staffService.createStaffUser(dto)

        // Update
        val updatedDto = dto.copy(
            email = "updated3@example.com",
            phone = "9998887777",
            position = "Senior Manager",
            hiredDate = LocalDate.of(2022, 6, 1)
        )
        val updated = staffService.updateStaffUser(saved.id, updatedDto)

        Assertions.assertEquals("updated3@example.com", updated.email)
        Assertions.assertEquals("9998887777", updated.phone)
        Assertions.assertEquals("Senior Manager", updated.position)
        Assertions.assertEquals(LocalDate.of(2022, 6, 1), updated.hiredDate)
    }

    @Test
    fun `delete a staff user`() {
        val dto = StaffDTO(
            email = "delete@example.com",
            phone = "2233445566",
            birthDate = LocalDate.of(1987, 4, 15),
            firstName = "Bob",
            lastName = "Johnson",
            position = "HR Specialist",
            hiredDate = LocalDate.of(2021, 7, 1)
        )
        val saved = staffService.createStaffUser(dto)

        // Delete
        staffService.deleteStaffUser(saved.id)

        // Check that delete is successful by throwing exception when trying to find the deleted user
        val exception = assertThrows<RuntimeException> {
            staffService.updateStaffUser(saved.id, dto)
        }

        Assertions.assertTrue(exception is UserNotFoundException)
    }

    @Test
    fun `create staff user with existing email should throw conflict exception`() {
        val dto = StaffDTO(
            email = "conflict@example.com",
            phone = "5551234567",
            birthDate = LocalDate.of(1992, 8, 8),
            firstName = "Clara",
            lastName = "Wilson",
            position = "Team Lead",
            hiredDate = LocalDate.of(2019, 4, 1)
        )

        // Create the first user
        staffService.createStaffUser(dto)

        // Attempt to create a second user with the same email should throw exception
        val exception = assertThrows<StaffEmailConflictException> {
            staffService.createStaffUser(dto)
        }

        Assertions.assertTrue(exception.message.contains("A staff user with email conflict@example.com already exists"))
    }
}