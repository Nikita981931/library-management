package ru.etu.library.service

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.security.core.userdetails.UsernameNotFoundException
import ru.etu.library.repository.UserRepository
import ru.etu.library.support.reader

class CustomUserDetailsServiceTest {
    private val repository = mock<UserRepository>()
    private val service = CustomUserDetailsService(repository)

    @Test fun `loads stored credentials and USER role`() {
        val saved = reader()
        whenever(repository.findByEmail(saved.email)).thenReturn(saved)
        val details = service.loadUserByUsername(saved.email)
        assertThat(details.username).isEqualTo(saved.email)
        assertThat(details.password).isEqualTo(saved.password)
        assertThat(details.authorities.map { it.authority }).containsExactly("ROLE_USER")
    }

    @Test fun `missing reader cannot authenticate`() {
        whenever(repository.findByEmail("absent@example.com")).thenReturn(null)
        assertThatThrownBy { service.loadUserByUsername("absent@example.com") }
            .isInstanceOf(UsernameNotFoundException::class.java)
    }
}
