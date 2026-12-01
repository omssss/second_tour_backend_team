package ru.nto.team

import org.springframework.stereotype.Service

@Service
class StaffService(private val staffRepository: StaffRepository) {
    fun profile(code: String): ProfileDto? {
        val res = getProfileByCode(code)
        if (res != null) {
            return ProfileDto(name = res.fullName)
        }
        return null
    }

    fun getProfileByCode(code: String): Staff? {
        return staffRepository.findByCode(code)
    }
}
