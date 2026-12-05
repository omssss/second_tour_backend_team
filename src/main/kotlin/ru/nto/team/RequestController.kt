package ru.nto.team

import jakarta.validation.ConstraintViolationException
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.time.Clock

// TODO: complete request API behavior, responses and errors.
@Validated
@RestController
@RequestMapping("/api/{code}/requests")
class RequestController(
    private val service: RequestService,
    private val staffService: StaffService,
    private val apiExceptionHandler: ApiExceptionHandler,
    private val clock: Clock
) {
    @GetMapping
    fun list(
        @PathVariable
        @Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String,
        @RequestParam(required = false)
        status: RequestStatus?
    ): ResponseEntity<List<RequestListDto>> {
        val id = staffService.getProfileByCode(code)?.id ?: throw ApiException.Unauthorized()
        return ResponseEntity.ok(service.list(id, status))
    }

    @GetMapping("/{id}")
    fun details(
        @PathVariable
        @Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String,
        @PathVariable
        id: Long
    ): ResponseEntity<RequestDetailsDto> {
        val hostId = staffService.getProfileByCode(code)?.id ?: throw ApiException.Unauthorized()
        val res = service.details(hostId, id) ?: throw ApiException.NotFound()
        return ResponseEntity.ok(res)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @PathVariable
        @Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String, @RequestBody body: CreateRequestBody
    ): RequestDetailsDto {
        val host = staffService.getProfileByCode(code) ?: throw ApiException.Unauthorized()
        val valid = RequestValidation.validateAndParse(body, clock)
        return service.create(host, valid)
    }

    @PostMapping("/{id}/cancel")
    fun cancel(
        @PathVariable
        @Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String, @PathVariable id: Long
    ): RequestDetailsDto {
        val hostId = staffService.getProfileByCode(code)?.id ?: throw ApiException.Unauthorized()
        return service.cancel(hostId, id)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintException(error: ConstraintViolationException): ResponseEntity<Map<String, String>> {
        return apiExceptionHandler.handleDomain(ApiException.InvalidCodeFormat())
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleRequestParameterException(error: MethodArgumentTypeMismatchException): ResponseEntity<Map<String, String>> {
        return apiExceptionHandler.handleDomain(ApiException.InvalidStatus())
    }
}
