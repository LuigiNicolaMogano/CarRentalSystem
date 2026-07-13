package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.controllers.*
import it.polito.wa2.g01.usermanagementservice.dtos.*
import it.polito.wa2.g01.usermanagementservice.entities.Staff
import it.polito.wa2.g01.usermanagementservice.repositories.StaffRepository
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class StaffServiceImpl(
    private val staffRepository: StaffRepository,
    private val userRepository: UserRepository
) : StaffService {

    private val logger = LoggerFactory.getLogger(StaffServiceImpl::class.java)

    override fun createStaffUser(staffDTO: StaffDTO): StaffDTO {
        logger.info("[createStaffUser] Attempting to create staff user with email='{}'", staffDTO.email)

        val existing = staffRepository.findByEmail(staffDTO.email ?: "")
        if (existing != null) {
            logger.warn("[createStaffUser] Email '{}' already in use", staffDTO.email)
            throw StaffEmailConflictException(staffDTO.email ?: "")
        }

        val staff= staffDTO.toStaffEntity()
        val saved = staffRepository.save(staff)
        logger.info("[createStaffUser] Successfully created staff user with ID={}", saved.getId())
        return saved.toStaffDTO()
    }

    override fun updateStaffUser(id: Long, staffDTO: StaffDTO): StaffDTO {
        logger.info("[updateStaffUser] Attempting to update staff user with ID={}", id)
        val staff = userRepository.findById(id).orElseThrow{
            logger.warn("[updateStaffUser] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        if (staff !is Staff) {
            logger.warn("[updateStaffUser] User with ID={} is not a Staff member", id)
            throw NotAStaffException(id)
        }

        val newEmail = staffDTO.email
        if (newEmail != null && newEmail != staff.email) {
            val emailOwner = staffRepository.findByEmail(newEmail)
            if (emailOwner != null && emailOwner.getId() != staff.getId()) {
                logger.warn("[updateStaffUser] Email '{}' already used by another staff member", newEmail)
                throw StaffEmailConflictException(newEmail)
            }
            staff.email = newEmail
        }
        staff.phone = staffDTO.phone ?: staff.phone
        staff.birthDate = staffDTO.birthDate
        staff.firstName = staffDTO.firstName ?: staff.firstName
        staff.lastName = staffDTO.lastName ?: staff.lastName
        staff.position = staffDTO.position ?: staff.position
        staff.hiredDate = staffDTO.hiredDate ?: staff.hiredDate

        val updated = staffRepository.save(staff)

        logger.info("[updateStaffUser] Successfully updated staff user with ID={}", id)
        return updated.toStaffDTO()
    }

    override fun deleteStaffUser(id: Long) {
        logger.info("[deleteStaffUser] Attempting to delete staff user with ID={}", id)
        val staff = userRepository.findById(id).orElseThrow{
            logger.warn("[deleteStaffUser] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        if (staff !is Staff) {
            logger.warn("[deleteStaffUser] User with ID={} is not a Staff member", id)
            throw NotAStaffException(id)
        }
        staffRepository.deleteById(id)
        logger.info("[deleteStaffUser] Successfully deleted staff user with ID={}", id)
    }

    override fun getStaffByEmail(email: String): StaffDTO {
        logger.info("[getStaffByEmail] Fetching staff with email='{}'", email)
        val staff = staffRepository.findByEmail(email) ?: throw StaffNotFoundException(email)
        return staff.toStaffDTO()
    }

}