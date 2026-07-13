package it.polito.wa2.g01.reservationservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class CarModelAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(CarModelNotFoundException::class)
    fun handleCarModelNotFound(ex: CarModelNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Car model not found"
            detail = ex.message
            type = URI("https://example.org/not-found-error")
        }
    }

    @ExceptionHandler(CarModelBrandConflictException::class)
    fun handleCarModelConflictException(ex: CarModelBrandConflictException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Conflict Error: Car model with the same name and brand already exists"
            detail = ex.message
            type = URI("https://example.org/conflict-error")
        }
    }

}

class CarModelNotFoundException(carModelId: Long) :
    RuntimeException("Car model with id $carModelId not found")

class CarModelBrandConflictException(model: String, brand: String) :
    ResponseStatusException(HttpStatus.CONFLICT, "A car model named $model and produced by $brand already exists")

