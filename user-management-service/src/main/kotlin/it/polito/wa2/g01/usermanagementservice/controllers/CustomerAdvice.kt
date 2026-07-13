package it.polito.wa2.g01.usermanagementservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class CustomerAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(NotACustomerException::class)
    fun handleCustomerNotFound(ex: NotACustomerException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "User is not a Customer"
            detail = ex.message
            type = URI("https://example.org/customer-not-found")
        }
    }

    @ExceptionHandler(CustomerEmailConflictException::class)
    fun handleCustomerEmailConflict(ex: CustomerEmailConflictException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Conflict Error: Email already in use"
            detail = ex.message
            type = URI("https://example.org/customer-email-conflict")
        }
    }
}


class CustomerEmailConflictException(email: String) :
    ResponseStatusException(HttpStatus.CONFLICT, "A customer with email $email already exists")

class NotACustomerException(id: Long) :
    RuntimeException("User with id $id exists but is not a customer")

class CustomerNotFoundException(email: String) :
    RuntimeException("Customer with email $email not found")