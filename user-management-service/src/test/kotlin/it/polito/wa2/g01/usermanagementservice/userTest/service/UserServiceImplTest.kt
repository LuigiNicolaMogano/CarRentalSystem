package it.polito.wa2.g01.usermanagementservice.userTest.service

import io.mockk.every
import io.mockk.mockk
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.entities.Customer
import it.polito.wa2.g01.usermanagementservice.entities.EntityBase
import it.polito.wa2.g01.usermanagementservice.entities.User
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import it.polito.wa2.g01.usermanagementservice.services.UserServiceImpl
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import java.time.LocalDate
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class UserServiceImplTest {

    private lateinit var userRepository: UserRepository
    private lateinit var service: UserServiceImpl

    @BeforeEach
    fun setUp() {
        userRepository = mockk()
        service = UserServiceImpl(userRepository)
    }

    private fun createCustomer(id: Long = 1L): Customer {
        val customer = Customer(
            email = "cust@example.com",
            phone = "123456",
            birthDate = LocalDate.of(1990, 1, 1),
            preferences = "eco",
            eligibility = true,
            reliabilityScore = 4.5,
            firstName = "test",
            lastName = "test"
        )
        val field = EntityBase::class.java.getDeclaredField("id")
        field.isAccessible = true
        field.set(customer, id)
        return customer
    }

    @Test
    fun `getAllUsers should return paged user DTOs`() {
        val customer = createCustomer()
        val page = PageImpl(listOf(customer as User))

        every {
            userRepository.findAll(PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id")))
        } returns page

        val result = service.getAllUsers(0, 10, "id,ASC")

        assertEquals(1, result.totalElements)
        assertTrue(result.content.first() is CustomerDTO)
    }

    @Test
    fun `getUserById should return customer DTO`() {
        val customer = createCustomer(5L)
        every { userRepository.findById(5L) } returns Optional.of(customer)

        val dto = service.getUserById(5L)

        assertTrue(dto is CustomerDTO)
        assertEquals("cust@example.com", dto.email)
    }

    @Test
    fun `getUserById should throw exception if user not found`() {
        every { userRepository.findById(99L) } returns Optional.empty()

        val exception = assertFailsWith<UserNotFoundException> {
            service.getUserById(99L)
        }

        assertTrue(exception.message!!.contains("User with id 99 not found"))
    }

    @Test
    fun `getUserRoleById should return CUSTOMER`() {
        val customer = createCustomer(7L)
        every { userRepository.findById(7L) } returns Optional.of(customer)

        val role = service.getUserRoleById(7L)

        assertEquals("CUSTOMER", role)
    }

    @Test
    fun `getUserRoleById should throw if user not found`() {
        every { userRepository.findById(88L) } returns Optional.empty()

        val exception = assertFailsWith<UserNotFoundException> {
            service.getUserRoleById(88L)
        }

        assertTrue(exception.message!!.contains("User with id 88 not found"))
    }

    @Test
    fun `getUserRoleById should throw if user type is unknown`() {
        val unknownUser = mockk<User>()
        every { userRepository.findById(100L) } returns Optional.of(unknownUser)

        assertFailsWith<IllegalStateException> {
            service.getUserRoleById(100L)
        }
    }
}