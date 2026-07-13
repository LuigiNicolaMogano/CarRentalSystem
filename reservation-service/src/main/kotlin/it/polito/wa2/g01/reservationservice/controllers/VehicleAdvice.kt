package it.polito.wa2.g01.reservationservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI


@RestControllerAdvice
class VehicleAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(VehicleNotFoundException::class)
    fun handleVehicleNotFound(ex: VehicleNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Vehicle not found"
            detail = ex.message
            type = URI("https://example.org/not-found-error")
        }
    }

    @ExceptionHandler(VehicleConflictException::class)
    fun handleVehicleConflictException(ex: VehicleConflictException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Conflict Error: A vehicle with the same licensePlate and vin already exists"
            detail = ex.message
            type = URI("https://example.org/conflict-error")
        }
    }

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgument(ex: IllegalArgumentException): Map<String, String> {
        return mapOf("error" to ex.message.orEmpty())
    }

    @ExceptionHandler(LicensePlateAlreadyExistsException::class)
    fun handleLicensePlateAlreadyExistsException(ex: LicensePlateAlreadyExistsException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("Error: ${ex.message}")
    }

    @ExceptionHandler(VinAlreadyExistsException::class)
    fun handleVinAlreadyExistsException(ex: VinAlreadyExistsException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("Error: ${ex.message}")
    }


    @ExceptionHandler(VehicleNotAvailableException::class)
    fun handleVehicleNotAvailable(ex: VehicleNotAvailableException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Vehicle is not available for renting"
            detail = ex.message
            type = URI("https://example.org/vehicle-not-available")
        }
    }

    @ExceptionHandler(VehicleStatusException::class)
    fun handleVehicleStatus(ex: VehicleStatusException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Vehicle is not in the correct status"
            detail = ex.message
            type = URI("https://example.org/vehicle-not-correct-status-error")
        }
    }

    @ExceptionHandler(VehicleMismatchException::class)
    fun handleVehicleMismatch(ex: VehicleMismatchException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Vehicle is not the same as the one in the reservation"
            detail = ex.message
            type = URI("https://example.org/vehicle-mismatch-error")
        }
    }
}

class VehicleNotFoundException(vehicleId: Long) : RuntimeException("Vehicle with id $vehicleId not found")

class VehicleConflictException(licensePlate: String, vin: String) : RuntimeException("A vehicle with the same licensePlate '$licensePlate' or vin '$vin' already exists")

class LicensePlateAlreadyExistsException(licensePlate: String) : RuntimeException("License plate '$licensePlate' already exists in the system.")

class VinAlreadyExistsException(vin: String) : RuntimeException("VIN '$vin' already exists in the system.")



class VehicleNotAvailableException(vehicleId: Long) :
    RuntimeException("Vehicle with ID $vehicleId is not available for renting")

class VehicleStatusException(vehicleId: Long) :
    RuntimeException("Vehicle with ID $vehicleId not in the correct status for this operation")

class VehicleMismatchException(reservationId: Long, vehicleId: Long) :
    RuntimeException("Vehicle ID mismatch for reservation ID: $reservationId, expected vehicle ID different from $vehicleId")
