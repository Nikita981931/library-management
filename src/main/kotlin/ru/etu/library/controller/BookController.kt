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
import ru.etu.library.dto.BookDTO
import ru.etu.library.dto.CreateBookDTO
import ru.etu.library.service.api.BookApiService
import org.springframework.web.bind.annotation.RequestParam

@RestController
@RequestMapping("/api/books")
class BookController(private val service: BookApiService) {
    @GetMapping
    fun findAll(): List<BookDTO> = service.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): BookDTO = service.findById(id)

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateBookDTO): ResponseEntity<BookDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody dto: CreateBookDTO): BookDTO =
        service.update(id, dto)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/search")
    fun search(@RequestParam title: String): List<BookDTO> = service.search(title)

    @GetMapping("/available")
    fun findAvailable(): List<BookDTO> = service.findAvailable()
}
