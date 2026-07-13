package it.polito.wa2.g01.reservationservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI


@RestControllerAdvice
class MaintenanceAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(MaintenanceNotFoundException::class)
    fun handleMaintenanceNotFound(ex: MaintenanceNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Maintenance record not found"
            detail = ex.message
            type = URI("https://example.org/maintenance-not-found")
        }
    }

    @ExceptionHandler(InvalidDateRangeException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidDateRangeException(ex: InvalidDateRangeException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid date range"
            detail = ex.message
            type = URI("https://example.org/invalid-date-range")
        }
    }

    @ExceptionHandler(InvalidDateException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDateException(ex: InvalidDateException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid date"
            detail = ex.message
            type = URI("https://example.org/invalid-date")
        }
    }

    @ExceptionHandler(InvalidStatusException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidStatusException(ex: InvalidStatusException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid status"
            detail = ex.message
            type = URI("https://example.org/invalid-status")
        }
    }

    @ExceptionHandler(InvalidIDException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidStatusException(ex: InvalidIDException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid ID"
            detail = ex.message
            type = URI("https://example.org/invalid-ID")
        }
    }


}


class MaintenanceNotFoundException(maintenanceId: Long, vehicleId: Long) :
    RuntimeException("Maintenance with id $maintenanceId not found for vehicle $vehicleId")

class InvalidDateRangeException : RuntimeException("Date range is invalid")

class InvalidDateException : RuntimeException("Format date is invalid")

class InvalidStatusException(message: String) : RuntimeException(message)

class InvalidIDException(message: String) : RuntimeException(message)
