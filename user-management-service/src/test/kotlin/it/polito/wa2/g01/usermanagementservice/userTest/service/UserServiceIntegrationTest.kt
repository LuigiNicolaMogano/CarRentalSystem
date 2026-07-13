package it.polito.wa2.g01.usermanagementservice.userTest.service

import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO
import it.polito.wa2.g01.usermanagementservice.services.CustomerService
import it.polito.wa2.g01.usermanagementservice.services.FleetManagerService
import it.polito.wa2.g01.usermanagementservice.services.StaffService
import it.polito.wa2.g01.usermanagementservice.services.UserService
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
class UserServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var userService: UserService

    @Autowired
    private lateinit var customerService: CustomerService

    @Autowired
    private lateinit var staffService: StaffService

    @Autowired
    private lateinit var fleetManagerService: FleetManagerService

    @Test
    fun `get user by id returns correct CustomerDTO`() {
        val dto = CustomerDTO(
            email = "customer@example.com",
            phone = "123123123",
            birthDate = LocalDate.of(1990, 1, 1),
            preferences = "email",
            eligibility = true,
            reliabilityScore = 3.5
        )
        val saved = customerService.createCustomer(dto)

        val userDTO = userService.getUserById(saved.id)

        Assertions.assertEquals(saved.email, userDTO.email)
        Assertions.assertEquals("CUSTOMER", userService.getUserRoleById(saved.id))
    }

    @Test
    fun `get user by id returns correct StaffDTO`() {
        val dto = StaffDTO(
            email = "staffuser@example.com",
            phone = "111222333",
            birthDate = LocalDate.of(1985, 5, 5),
            firstName = "Alice",
            lastName = "Staff",
            position = "Engineer",
            hiredDate = LocalDate.of(2021, 6, 1)
        )
        val saved = staffService.createStaffUser(dto)

        val userDTO = userService.getUserById(saved.id)

        Assertions.assertEquals(saved.email, userDTO.email)
        Assertions.assertEquals("STAFF", userService.getUserRoleById(saved.id))
    }

    @Test
    fun `get user by id returns correct FleetManagerDTO`() {
        val dto = FleetManagerDTO(
            email = "fleetmanager100@example.com",
            phone = "444555666",
            birthDate = LocalDate.of(1980, 3, 3),
            firstName = "Bob",
            lastName = "Fleet",
            position = "Manager",
            hiredDate = LocalDate.of(2020, 4, 1)
        )
        val saved = fleetManagerService.createFleetManager(dto)

        val userDTO = userService.getUserById(saved.id)

        Assertions.assertEquals(saved.email, userDTO.email)
        Assertions.assertEquals("FLEET_MANAGER", userService.getUserRoleById(saved.id))
    }

    @Test
    fun `get user by non-existent id throws exception`() {
        val exception = assertThrows<UserNotFoundException> {
            userService.getUserById(99999)
        }
        Assertions.assertTrue(exception.message?.contains("User with id 99999 not found") == true)
    }

    @Test
    fun `get all users with pagination and sorting`() {

        val countBefore = userService.getAllUsers(0, 100, "id,ASC").totalElements
        customerService.createCustomer(
            CustomerDTO(
                email = "tes20@example.com",
                phone = "1234567890",
                birthDate = LocalDate.of(1990, 1, 1),
                preferences = "email",
                eligibility = true,
                reliabilityScore = 5.0
            )
        )
        staffService.createStaffUser(
            StaffDTO(
                email = "staff2@example.com",
                phone = "9876543210",
                birthDate = LocalDate.of(1985, 7, 10),
                firstName = "John",
                lastName = "Doe",
                position = "Developer",
                hiredDate = LocalDate.of(2020, 5, 15)
            )
        )
        fleetManagerService.createFleetManager(
            FleetManagerDTO(
                email = "fleet20@example.com",
                phone = "3334445555",
                birthDate = LocalDate.of(1980, 1, 1),
                firstName = "Anna",
                lastName = "Rossi",
                position = "Fleet Head",
                hiredDate = LocalDate.of(2019, 1, 1)
            )
        )
        val countAfter = userService.getAllUsers(0, 100, "id,ASC").totalElements
        Assertions.assertEquals(countBefore + 3, countAfter)


    }
}