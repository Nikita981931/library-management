package ru.etu.library.dto

import jakarta.validation.constraints.NotBlank
import java.time.LocalDate

data class AuthorDTO(
    val id: Long?,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate?,
    val biography: String?,
)

data class CreateAuthorDTO(
    @field:NotBlank(message = "Имя автора обязательно")
    val firstName: String? = null,
    @field:NotBlank(message = "Фамилия автора обязательна")
    val lastName: String? = null,
    val birthDate: LocalDate? = null,
    val biography: String? = null,
)
