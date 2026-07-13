package it.polito.wa2.g01.usermanagementservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class FleetManagerAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(NotAFleetManagerException::class)
    fun handleFleetManagerNotFound(ex: NotAFleetManagerException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "User is not a FleetManager"
            detail = ex.message
            type = URI("https://example.org/fleetmanager-not-found")
        }
    }

    @ExceptionHandler(FleetManagerEmailConflictException::class)
    fun handleFleetManagerEmailConflict(ex: FleetManagerEmailConflictException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Conflict Error: Email already in use"
            detail = ex.message
            type = URI("https://example.org/fleetmanager-email-conflict")
        }
    }
}


class FleetManagerEmailConflictException(email: String) :
    ResponseStatusException(HttpStatus.CONFLICT, "A FleetManager user with email $email already exists")

class NotAFleetManagerException(id: Long) :
    RuntimeException("User with id $id exists but is not a FleetManager user")

class FleetManagerNotFoundException(email: String) :
    RuntimeException("FleetManager with email $email not found")