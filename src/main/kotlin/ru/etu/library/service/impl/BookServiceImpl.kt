package ru.etu.library.service.impl

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.entity.Book
import ru.etu.library.repository.BookRepository
import ru.etu.library.service.BookService

@Service
@Transactional(readOnly = true)
class BookServiceImpl(private val bookRepository: BookRepository) : BookService {
    override fun findAll(): List<Book> = bookRepository.findAll()

    override fun findById(id: Long): Book? = bookRepository.findById(id).orElse(null)

    @Transactional
    override fun save(book: Book): Book = bookRepository.save(book)

    @Transactional
    override fun deleteById(id: Long) = bookRepository.deleteById(id)

    override fun findByTitleContaining(title: String): List<Book> =
        bookRepository.findByTitleContainingIgnoreCase(title)

    override fun findByAuthorId(authorId: Long): List<Book> =
        bookRepository.findByAuthorId(authorId)

    override fun findAvailableBooks(): List<Book> =
        bookRepository.findByAvailableCopiesGreaterThan(0)

    override fun findByIsbn(isbn: String): Book? = bookRepository.findByIsbn(isbn)

    override fun findOverdueBooks(): List<Book> = bookRepository.findOverdueBooks()
}
