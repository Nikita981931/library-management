package ru.etu.library.config

import jakarta.persistence.EntityManager
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import org.springframework.core.annotation.Order
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.entity.Author
import ru.etu.library.entity.Book
import ru.etu.library.entity.Category
import ru.etu.library.entity.User
import ru.etu.library.repository.AuthorRepository
import ru.etu.library.repository.BookRepository
import ru.etu.library.repository.CategoryRepository
import ru.etu.library.repository.UserRepository
import java.time.LocalDate

@Component
@Order(1)
@ConditionalOnProperty(name = ["app.demo-data.enabled"], havingValue = "true", matchIfMissing = true)
class DataLoader(
    private val authorRepository: AuthorRepository,
    private val categoryRepository: CategoryRepository,
    private val bookRepository: BookRepository,
    private val userRepository: UserRepository,
    private val entityManager: EntityManager,
    private val passwordEncoder: PasswordEncoder,
) : CommandLineRunner {
    private val logger = LoggerFactory.getLogger(DataLoader::class.java)

    @Transactional
    override fun run(vararg args: String) {
        // Транзакционная блокировка предотвращает дубли при одновременных запусках.
        entityManager.createNativeQuery("SELECT 1 FROM pg_advisory_xact_lock(5302026)")
            .singleResult

        val fiction = categoryRepository.findByName("Художественная литература")
            ?: categoryRepository.save(Category("Художественная литература", "Романы, повести, рассказы"))
        categoryRepository.findByName("Научная литература")
            ?: categoryRepository.save(Category("Научная литература", "Учебники, научные труды"))
        categoryRepository.findByName("История")
            ?: categoryRepository.save(Category("История", "Исторические книги"))

        val tolstoy = authorRepository.findByLastNameContainingIgnoreCase("Толстой")
            .firstOrNull { it.firstName == "Лев" && it.lastName == "Толстой" }
            ?: authorRepository.save(
                Author("Лев", "Толстой", LocalDate.of(1828, 9, 9), "Русский писатель и мыслитель"),
            )
        val pushkin = authorRepository.findByLastNameContainingIgnoreCase("Пушкин")
            .firstOrNull { it.firstName == "Александр" && it.lastName == "Пушкин" }
            ?: authorRepository.save(
                Author("Александр", "Пушкин", LocalDate.of(1799, 6, 6), "Русский поэт, драматург и прозаик"),
            )

        bookRepository.findByIsbn("978-5-17-123456-7") ?: bookRepository.save(
            Book("Война и мир", "978-5-17-123456-7", tolstoy, fiction, LocalDate.of(1869, 1, 1), 5),
        )
        bookRepository.findByIsbn("978-5-17-123457-4") ?: bookRepository.save(
            Book("Евгений Онегин", "978-5-17-123457-4", pushkin, fiction, LocalDate.of(1833, 1, 1), 3),
        )

        val admin = userRepository.findByEmail("admin@library.com") ?: userRepository.save(
            User("admin@library.com", passwordEncoder.encode("password123"), "Администратор", "Системы"),
        )
        // Только прежний учебный пароль заменяется значением из четвёртой методички.
        if (passwordEncoder.matches("admin123", admin.password)) {
            admin.password = passwordEncoder.encode("password123")
        }
        userRepository.findByEmail("user@library.com") ?: userRepository.save(
            User("user@library.com", passwordEncoder.encode("password123"), "Пользователь", "Иванов"),
        )
        userRepository.findByEmail("librarian@library.com") ?: userRepository.save(
            User("librarian@library.com", passwordEncoder.encode("librarian123"), "Библиотекарь", "Главный"),
        )

        logger.info("Тестовые данные загружены успешно!")
        logger.info(
            "Данные библиотеки: категорий={}, авторов={}, книг={}, пользователей={}",
            categoryRepository.count(), authorRepository.count(),
            bookRepository.count(), userRepository.count(),
        )
    }
}
