package ru.etu.library.config

import jakarta.persistence.EntityManager
import jakarta.persistence.Query
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.security.crypto.password.PasswordEncoder
import ru.etu.library.entity.User
import ru.etu.library.repository.*
import ru.etu.library.support.*

class StartupComponentsTest {
    private val authors = mock<AuthorRepository>()
    private val categories = mock<CategoryRepository>()
    private val books = mock<BookRepository>()
    private val users = mock<UserRepository>()
    private val encoder = mock<PasswordEncoder>()
    private val em = mock<EntityManager>()
    private val query = mock<Query>()

    private fun prepareLock() {
        whenever(em.createNativeQuery("SELECT 1 FROM pg_advisory_xact_lock(5302026)")).thenReturn(query)
        whenever(query.singleResult).thenReturn(1)
    }

    @Test fun `migration encodes a legacy password while preserving identity`() {
        prepareLock()
        val saved = reader().apply { password = "legacy-secret" }
        whenever(users.findAll()).thenReturn(listOf(saved))
        whenever(encoder.encode("legacy-secret")).thenReturn("encoded")
        PasswordMigration(users, encoder, em).run()
        assertThat(saved.password).isEqualTo("encoded")
        assertThat(saved.id).isEqualTo(1)
        assertThat(saved.email).isEqualTo("reader@example.com")
    }

    @Test fun `migration leaves a valid BCrypt hash unchanged on restart`() {
        prepareLock()
        val stored = "\$2a\$10\$" + "a".repeat(53)
        val saved = reader().apply { password = stored }
        whenever(users.findAll()).thenReturn(listOf(saved))
        val migration = PasswordMigration(users, encoder, em)
        migration.run()
        migration.run()
        assertThat(saved.password).isEqualTo(stored)
        verifyNoInteractions(encoder)
    }

    @Test fun `loader reuses existing records instead of saving duplicates`() {
        prepareLock()
        whenever(categories.findByName(any())).thenReturn(category())
        whenever(authors.findByLastNameContainingIgnoreCase("Толстой")).thenReturn(listOf(author()))
        whenever(authors.findByLastNameContainingIgnoreCase("Пушкин"))
            .thenReturn(listOf(author().apply { firstName = "Александр"; lastName = "Пушкин" }))
        whenever(books.findByIsbn(any())).thenReturn(book())
        whenever(users.findByEmail(any())).thenReturn(reader())
        val loader = DataLoader(authors, categories, books, users, em, encoder)
        loader.run()
        loader.run()
        verify(authors, never()).save(any())
        verify(categories, never()).save(any())
        verify(books, never()).save(any())
        verify(users, never()).save(any())
        verify(encoder, never()).encode(any())
    }

    @Test fun `loader encodes all new demo passwords`() {
        prepareLock()
        whenever(categories.findByName(any())).thenReturn(category())
        whenever(authors.findByLastNameContainingIgnoreCase("Толстой")).thenReturn(listOf(author()))
        whenever(authors.findByLastNameContainingIgnoreCase("Пушкин"))
            .thenReturn(listOf(author().apply { firstName = "Александр"; lastName = "Пушкин" }))
        whenever(books.findByIsbn(any())).thenReturn(book())
        whenever(encoder.encode(any())).thenAnswer { "encoded:" + it.getArgument<String>(0) }
        doAnswer { withId(it.getArgument<User>(0)) }.whenever(users).save(any<User>())
        DataLoader(authors, categories, books, users, em, encoder).run()
        val captured = argumentCaptor<User>()
        verify(users, times(3)).save(captured.capture())
        assertThat(captured.allValues.map { it.password })
            .containsExactly("encoded:password123", "encoded:password123", "encoded:librarian123")
    }
}
