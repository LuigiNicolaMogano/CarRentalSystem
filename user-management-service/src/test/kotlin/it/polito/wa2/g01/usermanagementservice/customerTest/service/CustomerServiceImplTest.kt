package it.polito.wa2.g01.usermanagementservice.customerTest.service

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import it.polito.wa2.g01.usermanagementservice.controllers.CustomerEmailConflictException
import it.polito.wa2.g01.usermanagementservice.controllers.NotACustomerException
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.entities.Customer
import it.polito.wa2.g01.usermanagementservice.entities.EntityBase
import it.polito.wa2.g01.usermanagementservice.entities.User
import it.polito.wa2.g01.usermanagementservice.repositories.CustomerRepository
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import it.polito.wa2.g01.usermanagementservice.services.CustomerServiceImpl
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.Optional

class CustomerServiceImplTest {

    private lateinit var customerRepository: CustomerRepository
    private lateinit var userRepository: UserRepository
    private lateinit var service: CustomerServiceImpl

    @BeforeEach
    fun setup() {
        customerRepository = mockk()
        userRepository = mockk()
        service = CustomerServiceImpl(customerRepository, userRepository)
    }

    @Test
    fun `createCustomer should save and return new customer`() {
        val dto = CustomerDTO(
            email = "test@example.com",
            id = 100,
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )
        every { customerRepository.findByEmail("test@example.com") } returns null
        every { customerRepository.save(any()) } answers { firstArg() }

        val result = service.createCustomer(dto)

        Assertions.assertEquals("test@example.com", result.email)
        verify(exactly = 1) { customerRepository.save(any()) }
    }

    @Test
    fun `createCustomer should throw exception if email already exists`() {
        val dto = CustomerDTO(
            email = "duplicate@example.com",
            id = 100,
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )
        every { customerRepository.findByEmail("duplicate@example.com") } returns mockk()

        Assertions.assertThrows(CustomerEmailConflictException::class.java) {
            service.createCustomer(dto)
        }
    }

    @Test
    fun `updateCustomer should update and return customer`() {
        val id = 1L
        val existingCustomer = Customer(
            email = "old@example.com",
            phone = "123",
            birthDate = LocalDate.of(1990, 1, 1),
            preferences = "old",
            eligibility = false,
            reliabilityScore = 1.0,
            firstName = "test",
            lastName = "test"
        )

        val idField = EntityBase::class.java.getDeclaredField("id")
        idField.isAccessible = true
        idField.set(existingCustomer, id)

        val dto = CustomerDTO(
            email = "new@example.com",
            phone = "456",
            birthDate = LocalDate.of(1995, 5, 5),
            preferences = "new",
            eligibility = true,
            reliabilityScore = 3.0
        )

        every { userRepository.findById(id) } returns Optional.of(existingCustomer)
        every { customerRepository.findByEmail("new@example.com") } returns null
        every { customerRepository.save(any()) } answers { firstArg() }

        val result = service.updateCustomer(id, dto)

        Assertions.assertEquals("new@example.com", result.email)
        Assertions.assertEquals("456", result.phone)
        Assertions.assertEquals(3.0, result.reliabilityScore)
    }

@Test
fun `updateCustomer should throw NotACustomerException if user is not a Customer`() {
    val id = 2L


    val notCustomer = mockk<User>()
    every { userRepository.findById(id) } returns Optional.of(notCustomer)

    Assertions.assertThrows(NotACustomerException::class.java) {
        service.updateCustomer(id, CustomerDTO(email = "a@b.com", phone = "0000000000"))
    }
}
    @Test
    fun `deleteCustomer should remove customer`() {
        val id = 10L

        // Create a mock customer
        val customer = Customer(
            email = "a@b.com", phone = "0000000000", firstName = "test", lastName = "test",
            birthDate = LocalDate.of(2000, 1, 1), preferences = "test", eligibility = true, reliabilityScore = 5.0
        )

        // force the id to be set
        val idField = EntityBase::class.java.getDeclaredField("id")
        idField.isAccessible = true
        idField.set(customer, id)

        every { userRepository.findById(id) } returns Optional.of(customer)
        every { customerRepository.deleteById(id) } just Runs

        service.deleteCustomer(id)

        verify(exactly = 1) { customerRepository.deleteById(id) }
    }


    @Test
    fun `isCustomerEligible should return eligibility`() {
        val id = 10L

        val customer = Customer(
            email = "a@b.com",
            eligibility = true,
            phone = "0000000000",
            firstName = "test",
            lastName = "test",
            birthDate = LocalDate.of(2000, 1, 1)
        )

        // set the id field using reflection
        val idField = EntityBase::class.java.getDeclaredField("id")
        idField.isAccessible = true
        idField.set(customer, id)

        every { userRepository.findById(id) } returns Optional.of(customer)

        val result = service.isCustomerEligible(id)

        Assertions.assertTrue(result)
    }

}