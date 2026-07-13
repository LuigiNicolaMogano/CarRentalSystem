package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.dtos.UserDTO
import org.springframework.data.domain.Page
import org.springframework.validation.annotation.Validated


@Validated
interface UserService {
    fun getAllUsers(page: Int, size: Int, sort: String): Page<UserDTO>
    fun getUserById(id: Long): UserDTO
    fun getUserRoleById(id: Long): String
}