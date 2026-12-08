package ru.etu.library.controller

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseCookie
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.etu.library.dto.AuthMessage
import ru.etu.library.dto.LoginRequest
import ru.etu.library.dto.LoginResponse
import ru.etu.library.repository.UserRepository

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val userRepository: UserRepository,
    private val contextRepository: SecurityContextRepository,
    private val sessionStrategy: SessionAuthenticationStrategy,
) {
    @PostMapping("/login")
    fun login(
        @Valid @RequestBody dto: LoginRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): LoginResponse {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(dto.email, dto.password),
        )
        val user = userRepository.findByEmail(authentication.name)
            ?: throw BadCredentialsException("Неверный email или пароль")
        sessionStrategy.onAuthentication(authentication, request, response)
        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        SecurityContextHolder.setContext(context)
        // Spring Security 6 требует явно сохранить контекст для следующих запросов.
        contextRepository.saveContext(context, request, response)
        return LoginResponse("Успешный вход в систему", user.id, user.email, "USER")
    }

    @PostMapping("/logout")
    fun logout(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication?,
    ): AuthMessage {
        SecurityContextLogoutHandler().apply {
            setSecurityContextRepository(contextRepository)
        }.logout(request, response, authentication)
        val cookie = ResponseCookie.from("JSESSIONID", "")
            .path(request.contextPath.ifEmpty { "/" })
            .httpOnly(true).maxAge(0).build()
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString())
        return AuthMessage("Успешный выход из системы")
    }
}
