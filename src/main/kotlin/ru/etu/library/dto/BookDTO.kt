package ru.etu.library.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.time.LocalDate

data class BookDTO(
    val id: Long?,
    val title: String,
    val isbn: String,
    val publicationDate: LocalDate?,
    val availableCopies: Int,
    val authorId: Long?,
    val authorName: String?,
    val categoryId: Long?,
    val categoryName: String?,
)

data class CreateBookDTO(
    @field:NotBlank(message = "Название книги обязательно")
    val title: String? = null,
    @field:NotBlank(message = "ISBN обязателен")
    val isbn: String? = null,
    @field:NotNull(message = "Дата публикации обязательна")
    val publicationDate: LocalDate? = null,
    @field:NotNull(message = "Количество копий обязательно")
    @field:Positive(message = "Количество копий должно быть положительным")
    val availableCopies: Int? = null,
    @field:NotNull(message = "ID автора обязателен")
    @field:Positive(message = "ID автора должен быть положительным")
    val authorId: Long? = null,
    @field:NotNull(message = "ID категории обязателен")
    @field:Positive(message = "ID категории должен быть положительным")
    val categoryId: Long? = null,
)
