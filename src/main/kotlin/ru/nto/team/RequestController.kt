package ru.nto.team

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.validation.ConstraintViolationException
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.http.converter.HttpMessageNotReadableException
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
    private val objectMapper: ObjectMapper,
    private val apiExceptionHandler: ApiExceptionHandler,
    private val clock: Clock
) {
    private val CODE_REGEX = Regex("^[a-zA-Z0-9]{4}\$")

    @GetMapping
    fun list(
        @PathVariable
        @Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String,
        @RequestParam(required = false)
        status: String?,
    ): ResponseEntity<List<RequestListDto>> {
        val id = staffService.getProfileByCode(code)?.id ?: throw ApiException.Unauthorized()
        if (status == null) return ResponseEntity.ok(service.list(id, null))
        if (status.isBlank()) throw ApiException.InvalidStatus()
        try {
            return ResponseEntity.ok(service.list(id, RequestStatus.valueOf(status)))
        } catch (_: IllegalArgumentException) {
            throw ApiException.InvalidStatus()
        }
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
        //@Pattern(regexp = "^[a-zA-Z0-9]{4}$", message = "Invalid code format")
        code: String, @RequestBody rawJson: String
    ): RequestDetailsDto {
        val body: CreateRequestBody = try {
            objectMapper.readValue(rawJson)
        } catch (_: JsonProcessingException) {
            throw HttpMessageNotReadableException("")
        }
        if (!CODE_REGEX.matches(code)) throw ApiException.InvalidCodeFormat()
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
    fun handleConstraintException(): ResponseEntity<Map<String, String>> {
        return apiExceptionHandler.handleDomain(ApiException.InvalidCodeFormat())
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleRequestParameterException(): ResponseEntity<Map<String, String>> {
        return apiExceptionHandler.handleDomain(ApiException.InvalidStatus())
    }
}
