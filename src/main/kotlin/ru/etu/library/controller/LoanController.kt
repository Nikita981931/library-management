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
import ru.etu.library.dto.LoanDTO
import ru.etu.library.dto.CreateLoanDTO
import ru.etu.library.service.api.LoanApiService

@RestController
@RequestMapping("/api/loans")
class LoanController(private val service: LoanApiService) {
    @GetMapping
    fun findAll(): List<LoanDTO> = service.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): LoanDTO = service.findById(id)

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateLoanDTO): ResponseEntity<LoanDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody dto: CreateLoanDTO): LoanDTO =
        service.update(id, dto)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
