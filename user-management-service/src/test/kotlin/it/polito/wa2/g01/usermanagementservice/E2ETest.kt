package it.polito.wa2.g01.usermanagementservice

import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.*
import org.springframework.test.context.TestPropertySource
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
class E2ETest : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Test
    fun `Customer scenario`() {
        // 1. Create customer
        val newCustomer = CustomerDTO(
            email = "customer@example.com",
            firstName = "test",
            lastName = "test",
            phone = "0000000000",
            birthDate = LocalDate.of(2000, 1, 1),
            preferences = "test",
            eligibility = true,
            reliabilityScore = 5.0
        )


        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newCustomer, headers)

        val postResponse = restTemplate.postForEntity("/api/v1/customers/", request, CustomerDTO::class.java)

        println("Response body: $postResponse")
        assertEquals(HttpStatus.OK, postResponse.statusCode)
        assertNotNull(postResponse.body?.id)

        val customerID = postResponse.body!!.id

        // 2. Fetch the customer by ID
        val getResponse = restTemplate.getForEntity("/api/v1/users/$customerID", CustomerDTO::class.java)
        assertEquals(HttpStatus.OK, getResponse.statusCode)
        assertEquals("customer@example.com", getResponse.body!!.email)

        // 3. Update the customer
        val updatedCustomer = getResponse.body!!.copy(
            reliabilityScore = 4.0
        )
        val updateRequest = HttpEntity(updatedCustomer, headers)
        val putResponse = restTemplate.exchange(
            "/api/v1/customers/$customerID",
            HttpMethod.PUT,
            updateRequest,
            CustomerDTO::class.java
        )
        assertEquals(HttpStatus.OK, putResponse.statusCode)
        assertEquals(4.0, putResponse.body!!.reliabilityScore)

        // 4. Delete the customer
        val deleteResponse = restTemplate.exchange(
            "/api/v1/customers/$customerID",
            HttpMethod.DELETE,
            null,
            String::class.java
        )
        assertEquals(HttpStatus.OK, deleteResponse.statusCode)

        // 5. Try to fetch deleted customer
        val getDeletedResponse = restTemplate.getForEntity("/api/v1/users/$customerID", String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, getDeletedResponse.statusCode)
    }



    @Test
    fun `Staff scenario`() {
        // 1. Create Staff
        val newStaff = StaffDTO(
            email = "staff@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Developer",
            hiredDate = LocalDate.of(2020, 5, 15)
        )


        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newStaff, headers)

        val postResponse = restTemplate.postForEntity("/api/v1/staff/", request, StaffDTO::class.java)

        println("Response body: $postResponse")
        assertEquals(HttpStatus.OK, postResponse.statusCode)
        assertNotNull(postResponse.body?.id)

        val staffID = postResponse.body!!.id

        // 2. Fetch the Staff by ID
        val getResponse = restTemplate.getForEntity("/api/v1/users/$staffID", StaffDTO::class.java)
        assertEquals(HttpStatus.OK, getResponse.statusCode)
        assertEquals("staff@example.com", getResponse.body!!.email)

        // 3. Update the Staff
        val updatedStaff = getResponse.body!!.copy(
            position = "Senior Developer"
        )
        val updateRequest = HttpEntity(updatedStaff, headers)
        val putResponse = restTemplate.exchange(
            "/api/v1/staff/$staffID",
            HttpMethod.PUT,
            updateRequest,
            StaffDTO::class.java
        )
        assertEquals(HttpStatus.OK, putResponse.statusCode)
        assertEquals("Senior Developer", putResponse.body!!.position)

        // 4. Delete the Staff
        val deleteResponse = restTemplate.exchange(
            "/api/v1/staff/$staffID",
            HttpMethod.DELETE,
            null,
            String::class.java
        )
        assertEquals(HttpStatus.OK, deleteResponse.statusCode)

        // 5. Try to fetch deleted Staff
        val getDeletedResponse = restTemplate.getForEntity("/api/v1/users/$staffID", String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, getDeletedResponse.statusCode)
    }



    @Test
    fun `Fleet manager scenario`() {
        // 1. Create fleet manager
        val newFleetManager = FleetManagerDTO(
            email = "fleetmanager@example.com",
            phone = "9876543210",
            birthDate = LocalDate.of(1985, 7, 10),
            firstName = "John",
            lastName = "Doe",
            position = "Manager",
            hiredDate = LocalDate.of(2020, 5, 15)
        )


        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val request = HttpEntity(newFleetManager, headers)

        val postResponse = restTemplate.postForEntity("/api/v1/fleetmanagers/", request, FleetManagerDTO::class.java)

        println("Response body: $postResponse")
        assertEquals(HttpStatus.OK, postResponse.statusCode)
        assertNotNull(postResponse.body?.id)

        val fleetManagerID = postResponse.body!!.id

        // 2. Fetch the Fleet manager by ID
        val getResponse = restTemplate.getForEntity("/api/v1/users/$fleetManagerID", FleetManagerDTO::class.java)
        assertEquals(HttpStatus.OK, getResponse.statusCode)
        assertEquals("fleetmanager@example.com", getResponse.body!!.email)

        // 3. Update the Fleet manager
        val updatedFleetManager = getResponse.body!!.copy(
            position = "Senior Manager"
        )
        val updateRequest = HttpEntity(updatedFleetManager, headers)
        val putResponse = restTemplate.exchange(
            "/api/v1/fleetmanagers/$fleetManagerID",
            HttpMethod.PUT,
            updateRequest,
            FleetManagerDTO::class.java
        )
        assertEquals(HttpStatus.OK, putResponse.statusCode)
        assertEquals("Senior Manager", putResponse.body!!.position)

        // 4. Delete the Fleet manager
        val deleteResponse = restTemplate.exchange(
            "/api/v1/fleetmanagers/$fleetManagerID",
            HttpMethod.DELETE,
            null,
            String::class.java
        )
        assertEquals(HttpStatus.OK, deleteResponse.statusCode)

        // 5. Try to fetch deleted Fleet manager
        val getDeletedResponse = restTemplate.getForEntity("/api/v1/users/$fleetManagerID", String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, getDeletedResponse.statusCode)
    }

}