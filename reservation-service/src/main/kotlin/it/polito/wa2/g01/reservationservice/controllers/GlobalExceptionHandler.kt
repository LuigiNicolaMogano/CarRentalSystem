package it.polito.wa2.g01.reservationservice.controllers

import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.MethodArgumentNotValidException
import java.net.URI

import java.util.HashMap

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(ex: MethodArgumentNotValidException): ProblemDetail {
        logger.error("Validation error in request body: ${ex.message}")

        val errors = ex.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }

        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Validation error"
            this.properties = errors as Map<String, Any>
            type = URI("https://example.org/validation-error")
        }
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleValidationErrors(ex: ConstraintViolationException): ProblemDetail {
        logger.error("Constraint violation: ${ex.message}")

        val errors: MutableMap<String, String> = HashMap()
        ex.constraintViolations.forEach { violation ->
            errors[violation.propertyPath.toString()] = violation.message
        }

        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Validation error"
            this.properties = errors as Map<String, Any>
            type = URI("https://example.org/validation-error")
        }
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {
        logger.warn("Invalid argument in request: ${ex.message}")

        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid request parameter"
            detail = ex.message
            type = URI("https://example.org/invalid-argument")
        }
    }

}
