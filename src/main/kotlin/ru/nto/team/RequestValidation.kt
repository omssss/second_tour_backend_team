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

data class ValidatedDecisionBody(
    val status: RequestStatus,
    val comment: String? = null
)

private const val FULL_NAME = "fullName"
private const val STATUS = "status"
private const val COMMENT = "comment"
private const val INVALID_STATUS = "Допустимы только APPROVED и REJECTED"
private const val INVALID_COMMENT = "Укажите причину отклонения"
private const val PHONE = "phone"
private const val ORGANIZATION = "organization"
private const val PURPOSE = "purpose"
private const val VALID_FROM = "validFrom"
private const val VALID_TO = "validTo"
private const val INVALID_VALID_TO = "Invalid validTo"
private const val INVALID_VALID_FROM = "Invalid validFrom"
private const val INVALID_PURPOSE = "Invalid purpose"
private const val INVALID_ORGANIZATION = "Invalid organization"
private const val INVALID_PHONE_NUMBER = "Invalid phone number"
private const val INVALID_FULL_NAME = "Invalid full name"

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
            errors[FULL_NAME] = INVALID_FULL_NAME
        }

        if (phone.isNullOrEmpty() || !PHONE_REGEX.matches(phone)) {
            errors[PHONE] = INVALID_PHONE_NUMBER
        }

        if (organization != null && organization.length > 150) {
            errors[ORGANIZATION] = INVALID_ORGANIZATION
        }

        if (purpose.isNullOrEmpty() || purpose.length !in 5..200) {
            errors[PURPOSE] = INVALID_PURPOSE
        }

        val validFrom = parseStrictDateTime(validFromRaw)
        if (validFrom == null) {
            errors[VALID_FROM] = INVALID_VALID_FROM
        }

        val validTo = parseStrictDateTime(validToRaw)
        if (validTo == null) {
            errors[VALID_TO] = INVALID_VALID_TO
        }

        val now = LocalDateTime.now(clock)

        if (validFrom != null && validFrom.isBefore(now)) {
            errors[VALID_FROM] = INVALID_VALID_FROM
        }

        if (validTo != null && validFrom != null &&
            (!validTo.isAfter(validFrom) || validTo.toLocalDate() != validFrom.toLocalDate())
        ) {
            errors[VALID_TO] = INVALID_VALID_TO
        }

        if (errors.isNotEmpty()) {
            throw RequestBodyValidationException(errors)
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


    fun validateAndParseAdmin(body: DecisionBody): ValidatedDecisionBody {
        val errors = HashMap<String, String>()

        val statusRaw = body.status?.trim()
        val commentRaw = body.comment?.trim()?.takeIf { it.isNotEmpty() }
        var status: RequestStatus? = null

        if (statusRaw == null) {
            errors[STATUS] = INVALID_STATUS
        } else {
            try {
                status = RequestStatus.valueOf(statusRaw)
                if (status == RequestStatus.REJECTED || status == RequestStatus.APPROVED) {
                    if (status == RequestStatus.REJECTED) {
                        if (commentRaw == null || commentRaw.length !in 1..500) {
                            errors[COMMENT] = INVALID_COMMENT
                        }
                    }
                } else {
                    errors[STATUS] = INVALID_STATUS
                }
            } catch (_: IllegalArgumentException) {
                errors[STATUS] = INVALID_STATUS
            }
        }

        if (errors.isNotEmpty()) {
            throw RequestBodyValidationException(errors)
        }

        return ValidatedDecisionBody(
            status=status!!,
            comment=commentRaw
        )
    }

    private fun parseStrictDateTime(raw: String?): LocalDateTime? {
        if (raw.isNullOrEmpty()) return null
        return try {
            LocalDateTime.parse(raw, STRICT_FORMATTER)
        } catch (_: DateTimeParseException) {
            null
        }
    }

}
