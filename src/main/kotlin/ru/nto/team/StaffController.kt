package ru.nto.team

import jakarta.validation.ConstraintViolationException
import jakarta.validation.constraints.Pattern
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

// TODO: complete auth API behavior; this compilable route delegates to an unfinished service.
@Validated
@RestController
class StaffController(
    private val service: StaffService,
    private val apiExceptionHandler: ApiExceptionHandler
) {
    @GetMapping("/api/{code}/auth")
    fun profile(
        @PathVariable
        @Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String
    ): ResponseEntity<ProfileDto> {
        val res = service.profile(code)
        if (res != null) {
            return ResponseEntity.ok(res)
        }
        throw ApiException.Unauthorized()
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintException(error: ConstraintViolationException): ResponseEntity<Map<String, String>> {
        return apiExceptionHandler.handleDomain(ApiException.InvalidCodeFormat())
    }
}
