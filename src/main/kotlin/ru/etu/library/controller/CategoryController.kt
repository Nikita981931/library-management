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
import ru.etu.library.dto.CategoryDTO
import ru.etu.library.dto.CreateCategoryDTO
import ru.etu.library.service.api.CategoryApiService

@RestController
@RequestMapping("/api/categories")
class CategoryController(private val service: CategoryApiService) {
    @GetMapping
    fun findAll(): List<CategoryDTO> = service.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): CategoryDTO = service.findById(id)

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateCategoryDTO): ResponseEntity<CategoryDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody dto: CreateCategoryDTO): CategoryDTO =
        service.update(id, dto)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
