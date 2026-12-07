package ru.etu.library.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.etu.library.entity.Book

@Repository
interface BookRepository : JpaRepository<Book, Long> {
    fun findByTitleContainingIgnoreCase(title: String): List<Book>
    fun findByIsbn(isbn: String): Book?
    fun findByAuthorId(authorId: Long): List<Book>
    fun findByCategoryId(categoryId: Long): List<Book>
    fun findByAvailableCopiesGreaterThan(copies: Int): List<Book>

    @Query("SELECT b FROM Book b WHERE b.title LIKE %:title% AND b.author.lastName = :authorLastName")
    fun findByTitleAndAuthor(
        @Param("title") title: String,
        @Param("authorLastName") authorLastName: String,
    ): List<Book>

    @Query(
        "SELECT DISTINCT l.book FROM Loan l " +
            "WHERE l.dueDate < CURRENT_TIMESTAMP " +
            "AND l.status = ru.etu.library.entity.LoanStatus.ACTIVE",
    )
    fun findOverdueBooks(): List<Book>
}
