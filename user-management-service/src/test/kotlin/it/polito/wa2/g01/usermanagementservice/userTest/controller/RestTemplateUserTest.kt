package it.polito.wa2.g01.usermanagementservice.userTest.controller

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.dtos.UserDTO
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.context.TestPropertySource

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
@TestPropertySource(properties = ["spring.sql.init.mode=never"])
class RestTemplateUserTest : IntegrationTest() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `get all users with filters and sorting`() {
        val response = restTemplate.exchange(
            "/api/v1/users/?sort=id,desc",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.OK)

        val jsonNode = objectMapper.readTree(response.body)
        val content = jsonNode["content"]
        assert(content != null)
    }

    @Test
    fun `get all users paginated`() {
        val response = restTemplate.exchange(
            "/api/v1/users/?page=0&size=5",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.OK)

        val jsonNode = objectMapper.readTree(response.body)
        val pageNode = jsonNode["page"]
        val size = pageNode?.get("size")?.asInt() ?: -1
        assert(size <= 5)
    }

    @Test
    fun `invalid request - negative page`() {
        val response = restTemplate.exchange(
            "/api/v1/users/?page=-1",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body?.contains("Page index must be non-negative") == true)
    }

    @Test
    fun `invalid request - size zero`() {
        val response = restTemplate.exchange(
            "/api/v1/users/?size=0",
            HttpMethod.GET,
            null,
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body?.contains("Page size must be greater than zero") == true)
    }

    @Test
    fun `get user by id - not found`() {
        val userId = 99999L
        val response = restTemplate.getForEntity(
            "/api/v1/users/$userId",
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `get user by id - invalid id`() {
        val response = restTemplate.getForEntity(
            "/api/v1/users/0",
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
        assert(response.body?.contains("User ID must be positive") == true)
    }

    @Test
    fun `get user by id`() {
        val userId = 1L

        val response = restTemplate.getForEntity(
            "/api/v1/users/$userId",
            UserDTO::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.OK)
    }

    @Test
    fun `get user role by id`() {
        val userId = 1L

        val response = restTemplate.getForEntity(
            "/api/v1/users/$userId/role",
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.OK)
        val json = objectMapper.readTree(response.body)
        assert(json.has("role"))
    }

    @Test
    fun `get user role by id - not found`() {
        val userId = 99999L

        val response = restTemplate.getForEntity(
            "/api/v1/users/$userId/role",
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }


}