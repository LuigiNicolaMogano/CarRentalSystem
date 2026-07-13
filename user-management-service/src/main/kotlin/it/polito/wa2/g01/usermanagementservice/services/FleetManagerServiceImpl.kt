package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.controllers.*
import it.polito.wa2.g01.usermanagementservice.dtos.*
import it.polito.wa2.g01.usermanagementservice.entities.FleetManager
import it.polito.wa2.g01.usermanagementservice.repositories.FleetManagerRepository
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class FleetManagerServiceImpl(
    private val fleetManagerRepository: FleetManagerRepository,
    private val userRepository: UserRepository
) : FleetManagerService {

    private val logger = LoggerFactory.getLogger(FleetManagerServiceImpl::class.java)

    override fun createFleetManager(fleetManagerDTO: FleetManagerDTO): FleetManagerDTO {
        logger.info("[createFleetManager] Attempting to create fleet manager with email='{}'", fleetManagerDTO.email)
        val existing = fleetManagerRepository.findByEmail(fleetManagerDTO.email ?: "")
        if (existing != null) {
            logger.warn("[createFleetManager] Email '{}' already in use", fleetManagerDTO.email)
            throw FleetManagerEmailConflictException(fleetManagerDTO.email ?: "")
        }

        val fleetManager= fleetManagerDTO.toFleetManagerEntity()
        val saved = fleetManagerRepository.save(fleetManager)
        logger.info("[createFleetManager] Successfully created fleet manager with ID={}", saved.getId())
        return saved.toFleetManagerDTO()
    }

    override fun updateFleetManager(id: Long, @Valid fleetManagerDTO: FleetManagerDTO): FleetManagerDTO {
        logger.info("[updateFleetManager] Attempting to update fleet manager with ID={}", id)

        val fleetMan = userRepository.findById(id).orElseThrow{
            logger.warn("[updateFleetManager] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        // Check if the user is a FleetManager
        if (fleetMan !is FleetManager) {
            logger.warn("[updateFleetManager] User with ID={} is not a Fleet Manager member", id)
            throw NotAFleetManagerException(id)
        }
        // Check if the email is already taken by another FleetManager
        val newEmail = fleetManagerDTO.email
        if (newEmail != null && newEmail != fleetMan.email) {
            val emailOwner = fleetManagerRepository.findByEmail(newEmail)
            if (emailOwner != null && emailOwner.getId() != fleetMan.getId()) {
                logger.warn("[updateFleetManager] Email '{}' already used by another fleet manager member", newEmail)
                throw StaffEmailConflictException(newEmail)
            }
            fleetMan.email = newEmail
        }

        fleetMan.phone = fleetManagerDTO.phone ?: fleetMan.phone
        fleetMan.birthDate = fleetManagerDTO.birthDate
        fleetMan.firstName = fleetManagerDTO.firstName ?: fleetMan.firstName
        fleetMan.lastName = fleetManagerDTO.lastName ?: fleetMan.lastName
        fleetMan.position = fleetManagerDTO.position ?: fleetMan.position
        fleetMan.hiredDate = fleetManagerDTO.hiredDate ?: fleetMan.hiredDate

        val updated = fleetManagerRepository.save(fleetMan)
        logger.info("[updateFleetManager] Successfully updated fleet manager with ID={}", id)
        return updated.toFleetManagerDTO()

    }

    override fun deleteFleetManager(id: Long) {
        logger.info("[deleteFleetManager] Attempting to delete fleet manager with ID={}", id)

        val fleetMan = userRepository.findById(id).orElseThrow{
            logger.warn("[deleteFleetManager] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        if (fleetMan !is FleetManager) {
            logger.warn("[deleteFleetManager] User with ID={} is not a Fleet Manager member", id)
            throw NotAFleetManagerException(id)
        }
        fleetManagerRepository.deleteById(id)
        logger.info("[deleteFleetManager] Successfully deleted fleet manager with ID={}", id)
    }

    override fun getFleetManagerByEmail(email: String): FleetManagerDTO {
        logger.info("[getFleetManagerByEmail] Fetching fleet manager with email='{}'", email)
        val fleet = fleetManagerRepository.findByEmail(email) ?: throw FleetManagerNotFoundException(email)
        return fleet.toFleetManagerDTO()
    }

}