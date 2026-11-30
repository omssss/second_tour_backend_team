package ru.nto.team

import org.springframework.stereotype.Service

@Service
class StaffService(private val staffRepository: StaffRepository) {
    fun profile(code: String): ProfileDto? {
        val res = staffRepository.findByCode(code)
        if (res != null) {
            return ProfileDto(name = res.fullName)
        }
        return null
    }
}
