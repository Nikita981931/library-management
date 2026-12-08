package ru.etu.library.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import ru.etu.library.repository.BookRepository
import ru.etu.library.service.impl.BookServiceImpl
import ru.etu.library.support.book
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class BookServiceTest {
    @Mock lateinit var repository: BookRepository
    @InjectMocks lateinit var service: BookServiceImpl

    @Test fun `findAll returns repository result`() {
        val saved = book()
        whenever(repository.findAll()).thenReturn(listOf(saved))
        assertThat(service.findAll()).containsExactly(saved)
        verify(repository).findAll()
    }

    @Test fun `findById returns existing book`() {
        val saved = book()
        whenever(repository.findById(1)).thenReturn(Optional.of(saved))
        assertThat(service.findById(1)).isSameAs(saved)
    }

    @Test fun `findById returns null for missing book`() {
        whenever(repository.findById(99)).thenReturn(Optional.empty())
        assertThat(service.findById(99)).isNull()
    }

    @Test fun `save returns persisted book`() {
        val saved = book()
        whenever(repository.save(saved)).thenReturn(saved)
        assertThat(service.save(saved)).isSameAs(saved)
        verify(repository).save(saved)
    }

    @Test fun `delete delegates the requested ID`() {
        service.deleteById(7)
        verify(repository).deleteById(7)
    }

    @Test fun `title search uses case insensitive repository method`() {
        val saved = book()
        whenever(repository.findByTitleContainingIgnoreCase("война")).thenReturn(listOf(saved))
        assertThat(service.findByTitleContaining("война")).containsExactly(saved)
    }

    @Test fun `author search keeps the author ID`() {
        val saved = book()
        whenever(repository.findByAuthorId(2)).thenReturn(listOf(saved))
        assertThat(service.findByAuthorId(2)).containsExactly(saved)
    }

    @Test fun `available books require positive copies`() {
        whenever(repository.findByAvailableCopiesGreaterThan(0)).thenReturn(listOf(book()))
        assertThat(service.findAvailableBooks()).hasSize(1)
        verify(repository).findByAvailableCopiesGreaterThan(0)
    }

    @Test fun `ISBN search returns nullable result`() {
        whenever(repository.findByIsbn("absent")).thenReturn(null)
        assertThat(service.findByIsbn("absent")).isNull()
    }

    @Test fun `overdue search uses JPQL repository method`() {
        val saved = book()
        whenever(repository.findOverdueBooks()).thenReturn(listOf(saved))
        assertThat(service.findOverdueBooks()).containsExactly(saved)
    }
}
