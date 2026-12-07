package ru.etu.library.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class UserDTO(
    val id: Long?,
    val email: String,
    val firstName: String,
    val lastName: String,
    val createdAt: LocalDateTime,
)

data class CreateUserDTO(
    @field:NotBlank(message = "Email обязателен")
    @field:Email(message = "Некорректный email")
    val email: String? = null,
    @field:NotBlank(message = "Пароль обязателен")
    val password: String? = null,
    @field:NotBlank(message = "Имя обязательно")
    val firstName: String? = null,
    @field:NotBlank(message = "Фамилия обязательна")
    val lastName: String? = null,
)

data class UpdateUserDTO(
    @field:NotBlank(message = "Email обязателен")
    @field:Email(message = "Некорректный email")
    val email: String? = null,
    @field:NotBlank(message = "Имя обязательно")
    val firstName: String? = null,
    @field:NotBlank(message = "Фамилия обязательна")
    val lastName: String? = null,
    @field:Size(min = 1, message = "Новый пароль не должен быть пустым")
    val password: String? = null,
)
