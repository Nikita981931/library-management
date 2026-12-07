package ru.etu.library.dto

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import ru.etu.library.entity.LoanStatus
import java.time.LocalDateTime

data class LoanDTO(
    val id: Long?,
    val bookId: Long?,
    val bookTitle: String,
    val userId: Long?,
    val userName: String,
    val loanDate: LocalDateTime,
    val dueDate: LocalDateTime,
    val returnDate: LocalDateTime?,
    val status: LoanStatus,
)

data class CreateLoanDTO(
    @field:NotNull(message = "ID книги обязателен")
    @field:Positive(message = "ID книги должен быть положительным")
    val bookId: Long? = null,
    @field:NotNull(message = "ID читателя обязателен")
    @field:Positive(message = "ID читателя должен быть положительным")
    val userId: Long? = null,
    @field:NotNull(message = "Дата выдачи обязательна")
    val loanDate: LocalDateTime? = null,
    @field:NotNull(message = "Срок возврата обязателен")
    val dueDate: LocalDateTime? = null,
    val returnDate: LocalDateTime? = null,
    @field:NotNull(message = "Состояние выдачи обязательно")
    val status: LoanStatus? = LoanStatus.ACTIVE,
)
