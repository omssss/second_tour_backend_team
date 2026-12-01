package ru.nto.team

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

// TODO: implement domain errors and validation errors. This only makes unfinished routes usable.
sealed class ApiException(val status: Int, message: String) : RuntimeException(message) {
    class Unauthorized(message: String = "Unauthorized"): ApiException(401, message)
    class InvalidCodeFormat(): ApiException(400, message = "Invalid code format")
    class InvalidStatus(): ApiException(400, message = "Invalid status")
    class NotFound(): ApiException(404, message = "Request not found")
    class Unfinished(status: Int, message: String): ApiException(status, message)
}

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun handleDomain(error: ApiException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.status).body(mapOf("error" to error.message!!))
}
