package it.polito.wa2.g01.usermanagementservice.services

import io.swagger.v3.oas.annotations.Operation
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.*
import it.polito.wa2.g01.usermanagementservice.entities.*
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Transactional
@Validated
class UserServiceImpl(
    private val userRepository: UserRepository,
) : UserService {

    private val logger = LoggerFactory.getLogger(UserServiceImpl::class.java)

    @Operation
    override fun getAllUsers(page: Int, size: Int, sort: String): Page<UserDTO> {
        val sortParts = sort.split(",")
        val sortField = sortParts.getOrNull(0) ?: "id"
        val sortDirection = sortParts.getOrNull(1)?.uppercase() ?: "ASC"
        val pageable: Pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDirection), sortField))

        val userPage = userRepository.findAll(pageable)

        return userPage.map { user ->
            when (user) {
                is Customer -> user.toCustomerDTO()
                is Staff -> user.toStaffDTO()
                is FleetManager -> user.toFleetManagerDTO()
                else -> throw IllegalStateException("Unknown user type")
            }
        }
    }


    override fun getUserById(id: Long): UserDTO {
        val user = userRepository.findById(id).orElseThrow {
            logger.warn("[getUserById] User with ID={} not found", id)
            UserNotFoundException(id)
        }
        return when (user) {
            is Customer -> user.toCustomerDTO()
            is Staff -> user.toStaffDTO()
            is FleetManager -> user.toFleetManagerDTO()
            else -> throw IllegalStateException("Unknown user type")
        }
    }

    override fun getUserRoleById(id: Long): String {
        val user = userRepository.findById(id).orElseThrow {
            logger.warn("[getUserRoleById] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        return when (user) {
            is Customer -> "CUSTOMER"
            is Staff -> "STAFF"
            is FleetManager -> "FLEET_MANAGER"
            else -> throw IllegalStateException("Unknown user type")
        }
    }


}