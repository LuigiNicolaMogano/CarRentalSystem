package it.polito.wa2.g01.usermanagementservice.fleetManagerTest.service

import it.polito.wa2.g01.usermanagementservice.IntegrationTest
import it.polito.wa2.g01.usermanagementservice.controllers.FleetManagerEmailConflictException
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.FleetManagerDTO
import it.polito.wa2.g01.usermanagementservice.services.FleetManagerService
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.TestPropertySource
import java.time.LocalDate

@TestPropertySource(properties = ["spring.flyway.enabled=false"])
class FleetManagerServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var fleetManagerService: FleetManagerService

    @Test
    fun `create a fleet manager successfully`() {
        val dto = FleetManagerDTO(
            email = "fleet@example.com",
            phone = "3334445555",
            birthDate = LocalDate.of(1980, 1, 1),
            firstName = "Anna",
            lastName = "Rossi",
            position = "Fleet Head",
            hiredDate = LocalDate.of(2019, 1, 1)
        )

        val saved = fleetManagerService.createFleetManager(dto)

        Assertions.assertNotNull(saved.id)
        Assertions.assertEquals("fleet@example.com", saved.email)
        Assertions.assertEquals("Fleet Head", saved.position)
    }

    @Test
    fun `update an existing fleet manager`() {
        val dto = FleetManagerDTO(
            email = "updatefleet@example.com",
            phone = "4445556666",
            birthDate = LocalDate.of(1990, 2, 2),
            firstName = "Marco",
            lastName = "Verdi",
            position = "Fleet Supervisor",
            hiredDate = LocalDate.of(2020, 2, 2)
        )
        val saved = fleetManagerService.createFleetManager(dto)

        val updatedDto = dto.copy(
            email = "updatedfleet@example.com",
            phone = "7778889999",
            position = "Fleet Director",
            hiredDate = LocalDate.of(2023, 3, 3)
        )

        val updated = fleetManagerService.updateFleetManager(saved.id, updatedDto)

        Assertions.assertEquals("updatedfleet@example.com", updated.email)
        Assertions.assertEquals("7778889999", updated.phone)
        Assertions.assertEquals("Fleet Director", updated.position)
        Assertions.assertEquals(LocalDate.of(2023, 3, 3), updated.hiredDate)
    }

    @Test
    fun `delete a fleet manager`() {
        val dto = FleetManagerDTO(
            email = "deletefleet@example.com",
            phone = "2223334444",
            birthDate = LocalDate.of(1985, 5, 5),
            firstName = "Luca",
            lastName = "Bianchi",
            position = "Fleet Analyst",
            hiredDate = LocalDate.of(2018, 5, 5)
        )
        val saved = fleetManagerService.createFleetManager(dto)

        fleetManagerService.deleteFleetManager(saved.id)

        val exception = assertThrows<RuntimeException> {
            fleetManagerService.updateFleetManager(saved.id, dto)
        }

        Assertions.assertTrue(exception is UserNotFoundException)
    }

    @Test
    fun `create fleet manager with existing email should throw conflict exception`() {
        val dto = FleetManagerDTO(
            email = "conflictfleet@example.com",
            phone = "1234567890",
            birthDate = LocalDate.of(1995, 6, 6),
            firstName = "Francesca",
            lastName = "Gialli",
            position = "Fleet Coordinator",
            hiredDate = LocalDate.of(2022, 6, 6)
        )

        fleetManagerService.createFleetManager(dto)

        val exception = assertThrows<FleetManagerEmailConflictException> {
            fleetManagerService.createFleetManager(dto)
        }

        Assertions.assertTrue(exception.message.contains("A FleetManager user with email conflictfleet@example.com already exists"))
    }
}