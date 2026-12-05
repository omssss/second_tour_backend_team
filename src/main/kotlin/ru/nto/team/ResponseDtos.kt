package ru.nto.team

import java.time.LocalDateTime

// TODO: implement the exact response DTOs from specification §5.5 (Long IDs, null fields, dates).
class ProfileDto(val name: String)
class RequestListDto(
    val id: Long,
    val fullName: String,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime,
    val status: RequestStatus
)

class RequestDetailsDto(
    val id: Long,
    val fullName: String,
    val phone: String,
    val organization: String?,
    var purpose: String,
    var validFrom: LocalDateTime,
    var validTo: LocalDateTime,
    var status: RequestStatus,
    var comment: String?,
    var createdAt: LocalDateTime,
    var updatedAt: LocalDateTime
) {
    companion object {
        fun toDto(from: PassRequest): RequestDetailsDto {
            return RequestDetailsDto(
                id = from.id,
                fullName = from.fullName,
                phone = from.phone,
                organization = from.organization,
                purpose = from.purpose,
                validFrom = from.validFrom,
                validTo = from.validTo,
                status = from.status,
                comment = from.comment,
                createdAt = from.createdAt,
                updatedAt = from.updatedAt,
            )
        }
    }
}
