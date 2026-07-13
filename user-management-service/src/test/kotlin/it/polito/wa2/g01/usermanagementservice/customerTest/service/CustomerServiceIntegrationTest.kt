package it.polito.wa2.g01.usermanagementservice.customerTest.service

import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.services.CustomerService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.TestPropertySource
import java.time.LocalDate

@TestPropertySource(properties = ["spring.flyway.enabled=false"])
class CustomerServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var customerService: CustomerService

    @Test
    fun `create a customer successfully`() {
        val dto = CustomerDTO(
            email = "test231@example.com",
            phone = "1234567890",
            birthDate = LocalDate.of(1990, 1, 1),
            preferences = "email",
            eligibility = true,
            reliabilityScore = 5.0
        )

        val saved = customerService.createCustomer(dto)

        Assertions.assertNotNull(saved.id)
        Assertions.assertEquals("test231@example.com", saved.email)
        Assertions.assertEquals(true, saved.eligibility)
    }

    @Test
    fun `update an existing customer`() {
        // Create first
        val dto = CustomerDTO(
            email = "update@example.com",
            phone = "111222333",
            birthDate = LocalDate.of(1995, 5, 5),
            preferences = "sms",
            eligibility = false,
            reliabilityScore = 5.0
        )
        val saved = customerService.createCustomer(dto)

        // Update
        val updatedDto = dto.copy(
            email = "updated@example.com",
            phone = "999999999",
            eligibility = true,
            reliabilityScore = 4.0
        )
        val updated = customerService.updateCustomer(saved.id, updatedDto)

        Assertions.assertEquals("updated@example.com", updated.email)
        Assertions.assertEquals("999999999", updated.phone)
        Assertions.assertTrue(updated.eligibility == true)
        Assertions.assertEquals(4.0, updated.reliabilityScore)
    }

    @Test
    fun `delete a customer`() {
        val dto = CustomerDTO(
            email = "delete@example.com",
            phone = "123123123",
            birthDate = LocalDate.of(1992, 2, 2),
            preferences = "push",
            eligibility = false,
            reliabilityScore = 4.0
        )
        val saved = customerService.createCustomer(dto)

        // Delete
        customerService.deleteCustomer(saved.id)

        // Check that isCustomerEligible now throws because the customer is deleted
        val exception = assertThrows<RuntimeException> {
            customerService.isCustomerEligible(saved.id)
        }

        Assertions.assertTrue(exception is UserNotFoundException)
    }
    @Test
    fun `check eligibility for a customer`() {
        val dto = CustomerDTO(
            email = "eligible@example.com",
            phone = "333333333",
            birthDate = LocalDate.of(1988, 8, 8),
            preferences = "email",
            eligibility = true,
            reliabilityScore = 3.0
        )
        val saved = customerService.createCustomer(dto)

        val eligible = customerService.isCustomerEligible(saved.id)
        Assertions.assertTrue(eligible)
    }
}