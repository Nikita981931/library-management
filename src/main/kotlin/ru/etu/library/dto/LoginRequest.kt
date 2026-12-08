package ru.etu.library.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "Email обязателен")
    @field:Email(message = "Некорректный email")
    val email: String? = null,
    @field:NotBlank(message = "Пароль обязателен")
    val password: String? = null,
)

data class LoginResponse(
    val message: String,
    val userId: Long?,
    val email: String,
    val role: String,
)

data class AuthMessage(val message: String)
