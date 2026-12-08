package ru.etu.library.service.api

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.kotlin.*
import org.springframework.security.crypto.password.PasswordEncoder
import ru.etu.library.dto.*
import ru.etu.library.entity.*
import ru.etu.library.repository.*
import ru.etu.library.service.BookService
import ru.etu.library.service.UserService
import ru.etu.library.support.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Optional

class ApiServicesTest {
    private val books = mock<BookService>()
    private val users = mock<UserService>()
    private val authors = mock<AuthorRepository>()
    private val categories = mock<CategoryRepository>()
    private val bookRepository = mock<BookRepository>()
    private val userRepository = mock<UserRepository>()
    private val loans = mock<LoanRepository>()
    private val encoder = mock<PasswordEncoder>()
    private val bookApi = BookApiService(books, authors, categories, loans)
    private val userApi = UserApiService(users, loans, encoder)
    private val authorApi = AuthorApiService(authors, bookRepository)
    private val categoryApi = CategoryApiService(categories, bookRepository)
    private val loanApi = LoanApiService(loans, bookRepository, userRepository)
    private val bookRequest = CreateBookDTO("Новая книга", "new-isbn", LocalDate.of(2020, 1, 1), 3, 1, 1)
    private val loanRequest = CreateLoanDTO(1, 1, LocalDateTime.of(2026, 1, 1, 10, 0),
        LocalDateTime.of(2026, 1, 15, 10, 0))

    @Test fun `book DTO contains author and category names`() {
        whenever(books.findAll()).thenReturn(listOf(book()))
        val dto = bookApi.findAll().single()
        assertThat(dto.authorName).isEqualTo("Лев Толстой")
        assertThat(dto.categoryName).isEqualTo("Художественная литература")
    }

    @Test fun `book creation resolves references before saving`() {
        whenever(authors.findById(1)).thenReturn(Optional.of(author()))
        whenever(categories.findById(1)).thenReturn(Optional.of(category()))
        whenever(books.save(any())).thenAnswer { withId(it.getArgument<Book>(0), 11) }
        val dto = bookApi.create(bookRequest)
        assertThat(dto.id).isEqualTo(11)
        assertThat(dto.authorId).isEqualTo(1)
        assertThat(dto.availableCopies).isEqualTo(3)
    }

    @Test fun `unknown author prevents book creation`() {
        whenever(authors.findById(1)).thenReturn(Optional.empty())
        assertThatThrownBy { bookApi.create(bookRequest) }.isInstanceOf(InvalidReferenceException::class.java)
        verify(books, never()).save(any())
    }

    @Test fun `unknown category prevents book creation`() {
        whenever(authors.findById(1)).thenReturn(Optional.of(author()))
        whenever(categories.findById(1)).thenReturn(Optional.empty())
        assertThatThrownBy { bookApi.create(bookRequest) }.isInstanceOf(InvalidReferenceException::class.java)
        verify(books, never()).save(any())
    }

    @Test fun `book update keeps its ID`() {
        val saved = book()
        whenever(books.findById(1)).thenReturn(saved)
        whenever(authors.findById(1)).thenReturn(Optional.of(author()))
        whenever(categories.findById(1)).thenReturn(Optional.of(category()))
        whenever(books.save(saved)).thenReturn(saved)
        assertThat(bookApi.update(1, bookRequest).id).isEqualTo(1)
        assertThat(saved.title).isEqualTo("Новая книга")
    }

    @Test fun `missing book produces not found`() {
        whenever(books.findById(99)).thenReturn(null)
        assertThatThrownBy { bookApi.findById(99) }.isInstanceOf(ResourceNotFoundException::class.java)
    }

    @Test fun `book with loans cannot be deleted`() {
        whenever(books.findById(1)).thenReturn(book())
        whenever(loans.findByBookId(1)).thenReturn(listOf(loan()))
        assertThatThrownBy { bookApi.delete(1) }.isInstanceOf(ApiConflictException::class.java)
        verify(books, never()).deleteById(any())
    }

    @Test fun `book without loans can be deleted`() {
        whenever(books.findById(1)).thenReturn(book())
        whenever(loans.findByBookId(1)).thenReturn(emptyList())
        bookApi.delete(1)
        verify(books).deleteById(1)
    }

    @Test fun `new reader password is encoded before saving`() {
        whenever(encoder.encode("secret")).thenReturn("encoded-secret")
        whenever(users.save(any())).thenAnswer { withId(it.getArgument<User>(0)) }
        val dto = userApi.create(CreateUserDTO("new@example.com", "secret", "Имя", "Фамилия"))
        val saved = argumentCaptor<User>()
        verify(users).save(saved.capture())
        assertThat(saved.firstValue.password).isEqualTo("encoded-secret")
        assertThat(dto.email).isEqualTo("new@example.com")
        verify(encoder).encode("secret")
    }

    @Test fun `reader update without password keeps the existing hash`() {
        val saved = reader()
        whenever(users.findById(1)).thenReturn(saved)
        whenever(users.save(saved)).thenReturn(saved)
        userApi.update(1, UpdateUserDTO(saved.email, "Новое имя", "Фамилия"))
        assertThat(saved.password).isEqualTo("stored-hash")
        verifyNoInteractions(encoder)
    }

    @Test fun `reader update encodes a new password`() {
        val saved = reader()
        whenever(users.findById(1)).thenReturn(saved)
        whenever(users.save(saved)).thenReturn(saved)
        whenever(encoder.encode("new-secret")).thenReturn("new-hash")
        userApi.update(1, UpdateUserDTO(saved.email, "Имя", "Фамилия", "new-secret"))
        assertThat(saved.password).isEqualTo("new-hash")
    }

    @Test fun `reader with loans cannot be deleted`() {
        whenever(users.findById(1)).thenReturn(reader())
        whenever(loans.findByUserId(1)).thenReturn(listOf(loan()))
        assertThatThrownBy { userApi.delete(1) }.isInstanceOf(ApiConflictException::class.java)
        verify(users, never()).deleteById(any())
    }

    @Test fun `unknown email produces not found`() {
        whenever(users.findByEmail("missing@example.com")).thenReturn(null)
        assertThatThrownBy { userApi.findByEmail("missing@example.com") }
            .isInstanceOf(ResourceNotFoundException::class.java)
    }

    @Test fun `author with books is protected from cascade deletion`() {
        whenever(authors.findById(1)).thenReturn(Optional.of(author()))
        whenever(bookRepository.findByAuthorId(1)).thenReturn(listOf(book()))
        assertThatThrownBy { authorApi.delete(1) }.isInstanceOf(ApiConflictException::class.java)
        verify(authors, never()).delete(any())
    }

    @Test fun `author without books can be deleted`() {
        val saved = author()
        whenever(authors.findById(1)).thenReturn(Optional.of(saved))
        whenever(bookRepository.findByAuthorId(1)).thenReturn(emptyList())
        authorApi.delete(1)
        verify(authors).delete(saved)
    }

    @Test fun `author update keeps its ID`() {
        val saved = author()
        whenever(authors.findById(1)).thenReturn(Optional.of(saved))
        whenever(authors.save(saved)).thenReturn(saved)
        val dto = authorApi.update(1, CreateAuthorDTO("Александр", "Пушкин"))
        assertThat(dto.id).isEqualTo(1)
        assertThat(dto.lastName).isEqualTo("Пушкин")
    }

    @Test fun `category with books cannot be deleted`() {
        whenever(categories.findById(1)).thenReturn(Optional.of(category()))
        whenever(bookRepository.findByCategoryId(1)).thenReturn(listOf(book()))
        assertThatThrownBy { categoryApi.delete(1) }.isInstanceOf(ApiConflictException::class.java)
        verify(categories, never()).delete(any())
    }

    @Test fun `category without books can be deleted`() {
        val saved = category()
        whenever(categories.findById(1)).thenReturn(Optional.of(saved))
        whenever(bookRepository.findByCategoryId(1)).thenReturn(emptyList())
        categoryApi.delete(1)
        verify(categories).delete(saved)
    }

    @Test fun `category update keeps its ID`() {
        val saved = category()
        whenever(categories.findById(1)).thenReturn(Optional.of(saved))
        whenever(categories.save(saved)).thenReturn(saved)
        assertThat(categoryApi.update(1, CreateCategoryDTO("История")).name).isEqualTo("История")
        assertThat(saved.id).isEqualTo(1)
    }

    @Test fun `loan creation links an existing book and reader`() {
        whenever(bookRepository.findById(1)).thenReturn(Optional.of(book()))
        whenever(userRepository.findById(1)).thenReturn(Optional.of(reader()))
        doAnswer { withId(it.getArgument<Loan>(0)) }.whenever(loans).save(any<Loan>())
        val dto = loanApi.create(loanRequest)
        assertThat(dto.bookTitle).isEqualTo("Война и мир")
        assertThat(dto.userName).isEqualTo("Иван Иванов")
    }

    @ParameterizedTest
    @ValueSource(ints = [1, 2, 3, 4])
    fun `inconsistent loan dates and states are rejected`(scenario: Int) {
        val invalid = when (scenario) {
            1 -> loanRequest.copy(dueDate = loanRequest.loanDate!!.minusDays(1))
            2 -> loanRequest.copy(status = LoanStatus.RETURNED)
            3 -> loanRequest.copy(returnDate = loanRequest.loanDate!!.plusDays(1))
            else -> loanRequest.copy(status = LoanStatus.RETURNED, returnDate = loanRequest.loanDate!!.minusDays(1))
        }
        assertThatThrownBy { loanApi.create(invalid) }.isInstanceOf(InvalidLoanException::class.java)
        verify(loans, never()).save(any())
    }

    @Test fun `loan rejects an unknown book`() {
        whenever(bookRepository.findById(1)).thenReturn(Optional.empty())
        assertThatThrownBy { loanApi.create(loanRequest) }.isInstanceOf(InvalidReferenceException::class.java)
        verify(loans, never()).save(any())
    }

    @Test fun `loan deletion removes the requested record`() {
        val saved = loan()
        whenever(loans.findById(1)).thenReturn(Optional.of(saved))
        loanApi.delete(1)
        verify(loans).delete(saved)
    }
}
