package ru.etu.library.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.etu.library.dto.UserDTO
import ru.etu.library.dto.CreateUserDTO
import ru.etu.library.service.api.UserApiService
import ru.etu.library.dto.UpdateUserDTO

@RestController
@RequestMapping("/api/users")
class UserController(private val service: UserApiService) {
    @GetMapping
    fun findAll(): List<UserDTO> = service.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): UserDTO = service.findById(id)

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateUserDTO): ResponseEntity<UserDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody dto: UpdateUserDTO): UserDTO =
        service.update(id, dto)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/email/{email}")
    fun findByEmail(@PathVariable email: String): UserDTO = service.findByEmail(email)
}
