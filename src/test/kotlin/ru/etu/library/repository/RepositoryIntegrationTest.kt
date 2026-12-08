package ru.etu.library.repository

import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.test.context.ActiveProfiles
import ru.etu.library.entity.*
import java.time.LocalDate
import java.time.LocalDateTime

@DataJpaTest(showSql = false)
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoryIntegrationTest @Autowired constructor(
    private val authors: AuthorRepository,
    private val categories: CategoryRepository,
    private val books: BookRepository,
    private val users: UserRepository,
    private val loans: LoanRepository,
    private val em: EntityManager,
) {
    private lateinit var tolstoy: Author
    private lateinit var pushkin: Author
    private lateinit var fiction: Category
    private lateinit var history: Category
    private lateinit var ivan: User
    private lateinit var petr: User
    private lateinit var war: Book
    private lateinit var anna: Book
    private lateinit var onegin: Book
    private val now = LocalDateTime.now()

    @BeforeEach fun prepareData() {
        tolstoy = authors.save(Author("Лев", "Толстой"))
        pushkin = authors.save(Author("Александр", "Пушкин"))
        fiction = categories.save(Category("Художественная литература"))
        history = categories.save(Category("История"))
        ivan = users.save(User("ivan@example.com", "hash", "Иван", "Иванов"))
        petr = users.save(User("petr@example.com", "hash", "Пётр", "Петров"))
        war = books.save(Book("Война и мир", "war", tolstoy, fiction, LocalDate.of(1869, 1, 1), 5))
        anna = books.save(Book("Анна Каренина", "anna", tolstoy, fiction, availableCopies = 0))
        onegin = books.save(Book("Евгений Онегин", "onegin", pushkin, history, availableCopies = 3))
        em.flush()
        em.clear()
    }

    @Test fun `book CRUD persists fields and generated ID`() {
        val created = books.saveAndFlush(Book("Новая", "new", tolstoy, fiction, availableCopies = 2))
        val id = created.id!!
        assertThat(id).isPositive()
        em.clear()
        val loaded = books.findById(id).orElseThrow()
        assertThat(loaded.author!!.lastName).isEqualTo("Толстой")
        loaded.title = "Изменённая"
        books.saveAndFlush(loaded)
        em.clear()
        assertThat(books.findById(id).orElseThrow().title).isEqualTo("Изменённая")
        books.deleteById(id)
        books.flush()
        assertThat(books.findById(id)).isEmpty
    }

    @Test fun `book title search ignores Cyrillic case`() {
        assertThat(books.findByTitleContainingIgnoreCase("ВОЙНА").map { it.id }).containsExactly(war.id)
        assertThat(books.findByTitleContainingIgnoreCase("несуществующая")).isEmpty()
    }

    @Test fun `book ISBN identifies one book`() {
        assertThat(books.findByIsbn("onegin")!!.id).isEqualTo(onegin.id)
        assertThat(books.findByIsbn("missing")).isNull()
    }

    @Test fun `book author and category filters exclude other books`() {
        assertThat(books.findByAuthorId(tolstoy.id!!).map { it.id })
            .containsExactlyInAnyOrder(war.id, anna.id)
        assertThat(books.findByCategoryId(history.id!!).map { it.id }).containsExactly(onegin.id)
    }

    @Test fun `available books exclude zero copies`() {
        assertThat(books.findByAvailableCopiesGreaterThan(0).map { it.id })
            .containsExactlyInAnyOrder(war.id, onegin.id)
    }

    @Test fun `combined title and author JPQL applies both conditions`() {
        assertThat(books.findByTitleAndAuthor("Война", "Толстой").map { it.id }).containsExactly(war.id)
        assertThat(books.findByTitleAndAuthor("Война", "Пушкин")).isEmpty()
    }

    @Test fun `overdue book query excludes returned loans and duplicates`() {
        issue(war, ivan, now.minusDays(2))
        issue(war, petr, now.minusDays(3))
        issue(anna, ivan, now.minusDays(2), LoanStatus.RETURNED)
        issue(onegin, ivan, now.plusDays(2))
        assertThat(books.findOverdueBooks().map { it.id }).containsExactly(war.id)
    }

    @Test fun `author search matches first or last name ignoring case`() {
        assertThat(authors.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase("ЛЕВ", "нет")
            .map { it.id }).containsExactly(tolstoy.id)
        assertThat(authors.findByLastNameContainingIgnoreCase("ПУШ").map { it.id }).containsExactly(pushkin.id)
    }

    @Test fun `author JPQL excludes authors without books and counts books`() {
        authors.saveAndFlush(Author("Автор", "Без книг"))
        assertThat(authors.findAuthorsWithBooks().map { it.id })
            .containsExactlyInAnyOrder(tolstoy.id, pushkin.id)
        assertThat(authors.countBooksByAuthorId(tolstoy.id!!)).isEqualTo(2)
    }

    @Test fun `category queries support name fragment and existence`() {
        assertThat(categories.findByName("История")!!.id).isEqualTo(history.id)
        assertThat(categories.findByNameContainingIgnoreCase("ХУДОЖ").map { it.id }).containsExactly(fiction.id)
        assertThat(categories.existsByName("История")).isTrue()
        assertThat(categories.existsByName("Нет")).isFalse()
    }

    @Test fun `category names are unique in the database`() {
        assertThatThrownBy { categories.saveAndFlush(Category("История")) }
            .isInstanceOf(DataIntegrityViolationException::class.java)
    }

    @Test fun `reader queries find email and names`() {
        assertThat(users.findByEmail(ivan.email)!!.id).isEqualTo(ivan.id)
        assertThat(users.existsByEmail(ivan.email)).isTrue()
        assertThat(users.existsByEmail("none@example.com")).isFalse()
        assertThat(users.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase("ИВАН", "нет")
            .map { it.id }).containsExactly(ivan.id)
    }

    @Test fun `reader email is unique in the database`() {
        assertThatThrownBy { users.saveAndFlush(User(ivan.email, "hash", "Другое", "Имя")) }
            .isInstanceOf(DataIntegrityViolationException::class.java)
    }

    @Test fun `active readers query is distinct and excludes returned loans`() {
        issue(war, ivan, now.plusDays(2))
        issue(anna, ivan, now.plusDays(2))
        issue(onegin, petr, now.minusDays(1), LoanStatus.RETURNED)
        assertThat(users.findUsersWithActiveLoans().map { it.id }).containsExactly(ivan.id)
    }

    @Test fun `loan filters use reader book and state`() {
        val first = issue(war, ivan, now.minusDays(2))
        val second = issue(anna, ivan, now.plusDays(2), LoanStatus.RETURNED)
        issue(onegin, petr, now.plusDays(2))
        assertThat(loans.findByUserId(ivan.id!!).map { it.id })
            .containsExactlyInAnyOrder(first.id, second.id)
        assertThat(loans.findByUserIdAndStatus(ivan.id!!, LoanStatus.ACTIVE).map { it.id })
            .containsExactly(first.id)
        assertThat(loans.findByBookId(war.id!!).map { it.id }).containsExactly(first.id)
        assertThat(loans.findByStatus(LoanStatus.RETURNED).map { it.id }).containsExactly(second.id)
        assertThat(loans.findActiveLoanByBookAndUser(war.id!!, ivan.id!!)!!.id).isEqualTo(first.id)
        assertThat(loans.findActiveLoanByBookAndUser(anna.id!!, ivan.id!!)).isNull()
    }

    @Test fun `overdue loan query applies date and ACTIVE status`() {
        val expired = issue(war, ivan, now.minusDays(2))
        issue(anna, ivan, now.minusDays(2), LoanStatus.RETURNED)
        issue(onegin, petr, now.plusDays(2))
        assertThat(loans.findOverdueLoans(now).map { it.id }).containsExactly(expired.id)
    }

    @Test fun `author cascades persist and delete to books`() {
        val owner = Author("Новый", "Автор")
        val child = Book("Каскадная книга", "cascade", owner, fiction)
        owner.books.add(child)
        val saved = authors.saveAndFlush(owner)
        val childId = child.id!!
        em.clear()
        assertThat(authors.findById(saved.id!!).orElseThrow().books.map { it.id }).containsExactly(childId)
        authors.deleteById(saved.id!!)
        authors.flush()
        assertThat(books.existsById(childId)).isFalse()
    }

    @Test fun `reader cascades to loans without deleting a book`() {
        val owner = User("cascade@example.com", "hash", "Читатель", "Каскад")
        val child = Loan(war, owner, now.minusDays(1), now.plusDays(2))
        owner.loans.add(child)
        val saved = users.saveAndFlush(owner)
        val childId = child.id!!
        em.clear()
        assertThat(users.findById(saved.id!!).orElseThrow().loans.map { it.id }).containsExactly(childId)
        users.deleteById(saved.id!!)
        users.flush()
        assertThat(loans.existsById(childId)).isFalse()
        assertThat(books.existsById(war.id!!)).isTrue()
    }

    private fun issue(book: Book, user: User, due: LocalDateTime, status: LoanStatus = LoanStatus.ACTIVE) =
        loans.saveAndFlush(Loan(book, user, now.minusDays(10), due,
            if (status == LoanStatus.RETURNED) now.minusDays(1) else null, status))
}
