package it.polito.wa2.g01.reservationservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI


@RestControllerAdvice
class ReservationAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(ReservationNotFoundException::class)
    fun handleReservationNotFound(ex: ReservationNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Reservation not found"
            detail = ex.message
            type = URI("https://example.org/reservation-not-found-error")
        }
    }

    @ExceptionHandler(ReservationStatusException::class)
    fun handleReservationStatus(ex: ReservationStatusException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Reservation not in the correct status"
            detail = ex.message
            type = URI("https://example.org/reservation-not-correct-status-error")
        }
    }

    @ExceptionHandler(CustomerNotEligibleException::class)
    fun handleCustomerNotEligible(ex: CustomerNotEligibleException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Customer is not eligible"
            detail = ex.message
            type = URI("https://example.org/customer-not-eligible")
        }
    }

    @ExceptionHandler(NotACustomerException::class)
    fun handleCustomerNotFound(ex: NotACustomerException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "User is not a Customer"
            detail = ex.message
            type = URI("https://example.org/customer-not-found")
        }
    }

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "User Not Found"
            detail = ex.message
            type = URI("https://example.org/user-not-found")
        }
    }


}


class ReservationNotFoundException(reservationId: Long) :
    RuntimeException("Reservation with ID $reservationId not found")

class ReservationStatusException(reservationId: Long) :
    RuntimeException("Reservation with ID $reservationId is not in the correct status for this operation")

class CustomerNotEligibleException(userId: Long) :
    RuntimeException("Customer with ID $userId is not eligible to rent a vehicle")

class NotACustomerException(id: Long) :
    RuntimeException("User with id $id exists but is not a customer")

class UserNotFoundException(val id: Long) : RuntimeException("User with id $id not found")




