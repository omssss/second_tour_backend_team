package ru.nto.team

import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

// TODO: normalization, strict date parsing and collecting all available field errors.
data class ValidatedCreateRequest(
    val fullName: String,
    val phone: String,
    val organization: String?,
    val purpose: String,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime,
)

object RequestValidation {
    private val STRICT_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT)

    private val PHONE_REGEX = Regex("^\\+7[0-9]{10}$")

    fun validateAndParse(body: CreateRequestBody, clock: Clock): ValidatedCreateRequest {
        val errors = HashMap<String, String>()

        val fullName = body.fullName?.trim()
        val phone = body.phone?.trim()
        val organization = body.organization?.trim()?.takeIf { it.isNotEmpty() }
        val purpose = body.purpose?.trim()
        val validFromRaw = body.validFrom?.trim()
        val validToRaw = body.validTo?.trim()

        if (fullName.isNullOrEmpty() || fullName.length !in 5..150) {
            errors["fullName"] = "Invalid full name"
        }

        if (phone.isNullOrEmpty() || !PHONE_REGEX.matches(phone)) {
            errors["phone"] = "Invalid phone number"
        }

        if (organization != null && organization.length > 150) {
            errors["organization"] = "Invalid organization"
        }

        if (purpose.isNullOrEmpty() || purpose.length !in 5..200) {
            errors["purpose"] = "Invalid purpose"
        }

        val validFrom = parseStrictDateTime(validFromRaw)
        if (validFrom == null) {
            errors["validFrom"] = "Invalid validFrom"
        }

        val validTo = parseStrictDateTime(validToRaw)
        if (validTo == null) {
            errors["validTo"] = "Invalid validTo"
        }

        val now = LocalDateTime.now(clock)

        if (validFrom != null && validFrom.isBefore(now)) {
            errors["validFrom"] = "Invalid validFrom"
        }

        if (validTo != null && validFrom != null &&
            (!validTo.isAfter(validFrom) || validTo.toLocalDate() != validFrom.toLocalDate())
        ) {
            errors["validTo"] = "Invalid validTo"
        }

        if (errors.isNotEmpty()) {
            throw PassRequestValidationException(errors)
        }

        return ValidatedCreateRequest(
            fullName = fullName!!,
            phone = phone!!,
            organization = organization,
            purpose = purpose!!,
            validFrom = validFrom!!,
            validTo = validTo!!
        )

    }


    private fun parseStrictDateTime(raw: String?): LocalDateTime? {
        if (raw.isNullOrEmpty()) return null
        return try {
            LocalDateTime.parse(raw, STRICT_FORMATTER)
        } catch (ex: DateTimeParseException) {
            null
        }
    }

}
