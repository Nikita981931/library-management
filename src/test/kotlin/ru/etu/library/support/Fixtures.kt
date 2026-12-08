package ru.etu.library.support

import org.springframework.test.util.ReflectionTestUtils
import ru.etu.library.entity.Author
import ru.etu.library.entity.Book
import ru.etu.library.entity.Category
import ru.etu.library.entity.Loan
import ru.etu.library.entity.LoanStatus
import ru.etu.library.entity.User
import java.time.LocalDate
import java.time.LocalDateTime

fun <T : Any> withId(entity: T, id: Long = 1): T = entity.also {
    ReflectionTestUtils.setField(it, "id", id)
}

fun author() = withId(Author("Лев", "Толстой"))
fun category() = withId(Category("Художественная литература", "Романы"))
fun reader() = withId(User("reader@example.com", "stored-hash", "Иван", "Иванов"))
fun book() = withId(Book("Война и мир", "test-isbn", author(), category(), LocalDate.of(1869, 1, 1), 5))
fun loan() = withId(
    Loan(book(), reader(), LocalDateTime.of(2026, 1, 1, 10, 0),
        LocalDateTime.of(2026, 1, 15, 10, 0), status = LoanStatus.ACTIVE),
)
