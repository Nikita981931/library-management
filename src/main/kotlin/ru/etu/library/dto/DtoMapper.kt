package ru.etu.library.dto

import ru.etu.library.entity.Author
import ru.etu.library.entity.Book
import ru.etu.library.entity.Category
import ru.etu.library.entity.Loan
import ru.etu.library.entity.User

fun Book.toDTO() = BookDTO(
    id, title, isbn, publicationDate, availableCopies,
    author?.id, author?.let { "${it.firstName} ${it.lastName}" },
    category?.id, category?.name,
)

fun User.toDTO() = UserDTO(id, email, firstName, lastName, createdAt)

fun Author.toDTO() = AuthorDTO(id, firstName, lastName, birthDate, biography)

fun Category.toDTO() = CategoryDTO(id, name, description)

fun Loan.toDTO() = LoanDTO(
    id, book.id, book.title, user.id, "${user.firstName} ${user.lastName}",
    loanDate, dueDate, returnDate, status,
)
