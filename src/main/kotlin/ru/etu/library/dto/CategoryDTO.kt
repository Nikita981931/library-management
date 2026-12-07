package ru.etu.library.dto

import jakarta.validation.constraints.NotBlank

data class CategoryDTO(val id: Long?, val name: String, val description: String?)

data class CreateCategoryDTO(
    @field:NotBlank(message = "Название категории обязательно")
    val name: String? = null,
    val description: String? = null,
)
