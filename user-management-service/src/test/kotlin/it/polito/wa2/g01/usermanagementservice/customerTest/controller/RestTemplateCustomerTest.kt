package it.polito.wa2.g01.usermanagementservice.customerTest.controller

import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
@Transactional
@Rollback
class RestTemplateCustomerTest : IntegrationTest() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `create customer `() {
        val customerDTO = CustomerDTO(
            email = "test209@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )


        val postResponse = restTemplate.postForEntity(
            "/api/v1/customers/",
            customerDTO,
            CustomerDTO::class.java
        )
        println("Status: ${postResponse.statusCode}")
        println("Response body: ${postResponse.body}")
        assert(postResponse.statusCode == HttpStatus.OK)

        val created = postResponse.body!!
        assert(created.email == "test209@example.com")
    }

    @Test
    fun `create a customer with invalid fields`() {
        val customerDTO = CustomerDTO(
            email = "test@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = -5.0
        )
        val response = restTemplate.postForEntity("/api/v1/customers/", customerDTO, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `create a customer with duplicate email`() {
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

        // First creation
        restTemplate.postForEntity("/api/v1/customers/", customerDTO, CustomerDTO::class.java)

        // Second creation with same email
        val duplicateResponse = restTemplate.postForEntity("/api/v1/customers/", customerDTO, ProblemDetail::class.java)
        assert(duplicateResponse.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `update a customer with non-existent ID`() {
        val customerId = 999L
        val updatedCustomerDTO = CustomerDTO(
            customerId,
            email = "test@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        val entity = HttpEntity(updatedCustomerDTO)
        val response = restTemplate.exchange("/api/v1/customers/$customerId", HttpMethod.PUT, entity, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `update a customer`() {
        val customerId = 1L // Assuming this ID exists in the database
        val updatedCustomerDTO = CustomerDTO(
            email = "update231@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        val entity = HttpEntity(updatedCustomerDTO)
        val response = restTemplate.exchange("/api/v1/customers/$customerId", HttpMethod.PUT, entity, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.OK)
    }

    @Test
    fun `update a customer with same email`() {
        val customerId = 5L // Assuming this ID exists in the database
        val updatedCustomerDTO = CustomerDTO(
            email = "jane@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        val entity = HttpEntity(updatedCustomerDTO)
        val response = restTemplate.exchange("/api/v1/customers/$customerId", HttpMethod.PUT, entity, ProblemDetail::class.java)
        println(response.body)
        println("Status code: ${response.statusCode}")
        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `update a customer with invalid data`() {
        val customerId = 1L // Assuming this ID exists in the database
        val updatedCustomerDTO = CustomerDTO(
            email = "test@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = -5.0
        )

        val entity = HttpEntity(updatedCustomerDTO)
        val response = restTemplate.exchange("/api/v1/customers/$customerId", HttpMethod.PUT, entity, ProblemDetail::class.java)
        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `check customer eligibility - user is eligible`() {
        val userId = 1L // Assuming this ID corresponds to a valid customer

        // Sending GET request to the API endpoint
        val response = restTemplate.exchange(
            "/api/v1/customers/$userId/eligibility",
            HttpMethod.GET,
            null, // No request body
            Boolean::class.java
        )

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body == true) // Assuming the user is eligible
    }


    @Test
    fun `check customer eligibility - user not found`() {
        val userId = 999L // Assuming this ID does not exist in the database

        // Sending GET request to the API endpoint
        val response = restTemplate.exchange(
            "/api/v1/customers/$userId/eligibility",
            HttpMethod.GET,
            null, // No request body
            ProblemDetail::class.java
        )

        // Verifica che lo status sia 404 Not Found
        assert(response.statusCode == HttpStatus.NOT_FOUND)

        // Verifica che la risposta contenga il titolo dell'errore "User not found"
        val problemDetail = response.body!!
        println(problemDetail)
        assert(problemDetail.detail == "User with id $userId not found")
    }


    @Test
    fun `check customer eligibility - user exists but not a customer`() {
        val userId = 3L // Assuming this ID corresponds to an existing user who is not a customer

        // Sending GET request to the API endpoint
        val response = restTemplate.exchange(
            "/api/v1/customers/$userId/eligibility",
            HttpMethod.GET,
            null, // No request body
            ProblemDetail::class.java
        )

        assert(response.statusCode == HttpStatus.BAD_REQUEST)

        val problemDetail = response.body!!
        println(problemDetail)
        assert(problemDetail.detail== "User with id $userId exists but is not a customer")
        assert(problemDetail.status == 400)


    }

    @Test
    fun `delete customer - customer deleted successfully`() {
        val customerDTO = CustomerDTO(
            email = "test209@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )

        val postResponse = restTemplate.postForEntity(
            "/api/v1/customers/",
            customerDTO,
            CustomerDTO::class.java
        )
        assert(postResponse.statusCode == HttpStatus.OK)

        val idCreated = postResponse.body!!.id

        val response = restTemplate.exchange(
            "/api/v1/customers/$idCreated",
            HttpMethod.DELETE,
            null,
            Map::class.java
        )

        println(response.statusCode)
        assert(response.statusCode == HttpStatus.OK)

        val responseBody = response.body
        assert(responseBody?.get("message") == "Customer deleted successfully")
    }

    @Test
    fun `delete customer- not found`() {
        val customerId=999L
        val response = restTemplate.exchange(
            "/api/v1/customers/${customerId}", HttpMethod.DELETE, null,                              // Nessun corpo della richiesta
            ProblemDetail::class.java
        )
        println(response)
        assert(response.statusCode == HttpStatus.NOT_FOUND)
        val problemDetail = response.body!!

        assert(problemDetail.detail == "User with id $customerId not found")
    }
}