package ru.etu.library.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import ru.etu.library.repository.UserRepository
import ru.etu.library.service.impl.UserServiceImpl
import ru.etu.library.support.reader
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class UserServiceTest {
    @Mock lateinit var repository: UserRepository
    @InjectMocks lateinit var service: UserServiceImpl

    @Test fun `findAll returns readers`() {
        val saved = reader()
        whenever(repository.findAll()).thenReturn(listOf(saved))
        assertThat(service.findAll()).containsExactly(saved)
    }

    @Test fun `findById returns reader`() {
        val saved = reader()
        whenever(repository.findById(1)).thenReturn(Optional.of(saved))
        assertThat(service.findById(1)).isSameAs(saved)
    }

    @Test fun `findById returns null when missing`() {
        whenever(repository.findById(99)).thenReturn(Optional.empty())
        assertThat(service.findById(99)).isNull()
    }

    @Test fun `save keeps an already prepared password hash`() {
        val saved = reader()
        whenever(repository.save(saved)).thenReturn(saved)
        assertThat(service.save(saved).password).isEqualTo("stored-hash")
        verify(repository).save(saved)
    }

    @Test fun `delete passes requested ID`() {
        service.deleteById(3)
        verify(repository).deleteById(3)
    }

    @Test fun `findByEmail returns existing reader`() {
        val saved = reader()
        whenever(repository.findByEmail(saved.email)).thenReturn(saved)
        assertThat(service.findByEmail(saved.email)).isSameAs(saved)
    }

    @Test fun `findByEmail returns null when missing`() {
        whenever(repository.findByEmail("absent@example.com")).thenReturn(null)
        assertThat(service.findByEmail("absent@example.com")).isNull()
    }
}
