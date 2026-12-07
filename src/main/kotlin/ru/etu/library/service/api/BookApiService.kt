package ru.etu.library.service.api

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.dto.BookDTO
import ru.etu.library.dto.CreateBookDTO
import ru.etu.library.dto.toDTO
import ru.etu.library.entity.Book
import ru.etu.library.repository.AuthorRepository
import ru.etu.library.repository.CategoryRepository
import ru.etu.library.repository.LoanRepository
import ru.etu.library.service.BookService

@Service
@Transactional(readOnly = true)
class BookApiService(
    private val bookService: BookService,
    private val authorRepository: AuthorRepository,
    private val categoryRepository: CategoryRepository,
    private val loanRepository: LoanRepository,
) {
    // DTO создаётся внутри транзакции: LAZY-связи доступны при open-in-view=false.
    fun findAll(): List<BookDTO> = bookService.findAll().map { it.toDTO() }

    fun findById(id: Long): BookDTO = getBook(id).toDTO()

    fun search(title: String): List<BookDTO> =
        bookService.findByTitleContaining(title).map { it.toDTO() }

    fun findAvailable(): List<BookDTO> = bookService.findAvailableBooks().map { it.toDTO() }

    @Transactional
    fun create(dto: CreateBookDTO): BookDTO {
        val book = Book(requireNotNull(dto.title), requireNotNull(dto.isbn))
        applyData(book, dto)
        return bookService.save(book).toDTO()
    }

    @Transactional
    fun update(id: Long, dto: CreateBookDTO): BookDTO {
        val book = getBook(id)
        applyData(book, dto)
        return bookService.save(book).toDTO()
    }

    @Transactional
    fun delete(id: Long) {
        getBook(id)
        if (loanRepository.findByBookId(id).isNotEmpty()) {
            throw ApiConflictException("Нельзя удалить книгу, для которой существуют выдачи")
        }
        bookService.deleteById(id)
    }

    private fun getBook(id: Long): Book =
        bookService.findById(id) ?: throw ResourceNotFoundException("Книга", id)

    private fun applyData(book: Book, dto: CreateBookDTO) {
        val authorId = requireNotNull(dto.authorId)
        val categoryId = requireNotNull(dto.categoryId)
        val author = authorRepository.findById(authorId).orElseThrow {
            InvalidReferenceException("Автор", authorId)
        }
        val category = categoryRepository.findById(categoryId).orElseThrow {
            InvalidReferenceException("Категория", categoryId)
        }
        book.title = requireNotNull(dto.title)
        book.isbn = requireNotNull(dto.isbn)
        book.publicationDate = requireNotNull(dto.publicationDate)
        book.availableCopies = requireNotNull(dto.availableCopies)
        book.author = author
        book.category = category
    }
}
