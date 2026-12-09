package ru.nto.team

import org.springframework.web.bind.annotation.*

// TODO: decision behavior. The admin-key check is already protected infrastructure.
@RestController
class AdminRequestController(private val service: RequestService) {
    @PatchMapping("/api/admin/requests/{id}")
    fun decide(@PathVariable id: Long, @RequestBody body: DecisionBody) {
        val pass = service.getPass(id)
        service.decide(
            pass,
            RequestValidation.validateAndParseAdmin(body)
        )
    }
}
