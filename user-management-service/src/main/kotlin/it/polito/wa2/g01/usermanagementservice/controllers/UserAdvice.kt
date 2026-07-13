package it.polito.wa2.g01.usermanagementservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.net.URI

@RestControllerAdvice
class UserAdvice {

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "User Not Found"
            detail = ex.message
            type = URI("https://example.org/user-not-found")
        }
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ProblemDetail> {
        val problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Bad Request"
            detail = ex.message
            type = URI("https://example.org/bad-request")
        }
        return ResponseEntity(problemDetail, HttpStatus.BAD_REQUEST)
    }


}
class UserNotFoundException(val id: Long) : RuntimeException("User with id $id not found")

data class ProblemDetail(
    val title: String,
    val detail: String,
    val status: Int,
    val instance: String? = null
)
