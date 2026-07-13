package it.polito.wa2.g01.usermanagementservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class StaffAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(NotAStaffException::class)
    fun handleStaffNotFound(ex: NotAStaffException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "User is not a Staff member"
            detail = ex.message
            type = URI("https://example.org/staff-not-found")
        }
    }

    @ExceptionHandler(StaffEmailConflictException::class)
    fun handleStaffEmailConflict(ex: StaffEmailConflictException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Conflict Error: Email already in use"
            detail = ex.message
            type = URI("https://example.org/staff-email-conflict")
        }
    }
}


class StaffEmailConflictException(email: String) :
    ResponseStatusException(HttpStatus.CONFLICT, "A staff user with email $email already exists")

class NotAStaffException(id: Long) :
    RuntimeException("User with id $id exists but is not a staff user")

class StaffNotFoundException(email: String) :
    RuntimeException("Staff with email $email not found")