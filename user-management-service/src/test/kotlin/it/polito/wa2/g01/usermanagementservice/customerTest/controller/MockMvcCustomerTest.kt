package it.polito.wa2.g01.usermanagementservice.customerTest.controller

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class MockMvcCustomerTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `create a new customer`() {
        val customerDTO = CustomerDTO(
            email = "test2@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        mockMvc.post("/api/v1/customers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(customerDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.firstName") { value("test") }
            jsonPath("$.email") { value("test2@example.com") }
        }
    }

    @Test
    fun `update an existing customer`() {
        val customerId = 1L
        val updatedCustomerDTO = CustomerDTO(
            email = "testUpdate@example.com",
            firstName = "testUpdate",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        mockMvc.put("/api/v1/customers/$customerId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedCustomerDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.firstName") { value("testUpdate") }
            jsonPath("$.email") { value("testUpdate@example.com") }
        }
    }

    @Test
    fun `delete a customer`() {
        val customerId = 1L

        mockMvc.delete("/api/v1/customers/$customerId") {
        }.andExpect {
            status { isOk() }
            jsonPath("$.message") { value("Customer deleted successfully") }
        }
    }


    @Test
    fun `check if customer is eligible`() {
        val userId = 4

        mockMvc.get("/api/v1/customers/$userId/eligibility") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$") { value(true) } // Assuming the user is eligible
        }
    }

    @Test
    fun `create a customer with existing email`() {
        val customerDTO = CustomerDTO(
            email = "test@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        mockMvc.post("/api/v1/customers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(customerDTO)
        }

        val customer2DTO = CustomerDTO(
            email = "test@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        ) // Same email as the previous one

        mockMvc.post("/api/v1/customers/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(customer2DTO)
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    fun `update a non-existing customer`() {
        val customerId = 999L
        val updatedCustomerDTO = CustomerDTO(
            customerId,

            email = "nonexistent@example.com",
            firstName = "testNonExistent",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        mockMvc.put("/api/v1/customers/$customerId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedCustomerDTO)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `delete a non-existing customer`() {
        val customerId = 999L

        mockMvc.delete("/api/v1/customers/$customerId") {
        }.andExpect {
            status { isNotFound() }
        }
    }
}