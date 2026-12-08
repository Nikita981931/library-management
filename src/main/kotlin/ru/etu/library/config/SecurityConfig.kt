package ru.etu.library.config

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.DispatcherType
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import ru.etu.library.controller.ApiError
import ru.etu.library.service.CustomUserDetailsService

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun authenticationProvider(
        users: CustomUserDetailsService,
        encoder: PasswordEncoder,
    ): DaoAuthenticationProvider = DaoAuthenticationProvider().apply {
        setUserDetailsService(users)
        setPasswordEncoder(encoder)
    }

    @Bean
    fun authenticationManager(provider: DaoAuthenticationProvider): AuthenticationManager =
        ProviderManager(provider)

    @Bean
    fun securityContextRepository(): SecurityContextRepository = HttpSessionSecurityContextRepository()

    @Bean
    fun sessionAuthenticationStrategy(): SessionAuthenticationStrategy =
        ChangeSessionIdAuthenticationStrategy()

    @Bean
    fun filterChain(
        http: HttpSecurity,
        provider: DaoAuthenticationProvider,
        repository: SecurityContextRepository,
        mapper: ObjectMapper,
    ): SecurityFilterChain {
        http
            // Конфигурация учебного API из методички; запросы выполняются из Postman.
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/**").hasRole("USER")
                    .anyRequest().authenticated()
            }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED) }
            .securityContext {
                it.securityContextRepository(repository).requireExplicitSave(true)
            }
            .authenticationProvider(provider)
            .requestCache { it.disable() }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .logout { it.disable() }
            .exceptionHandling {
                it.authenticationEntryPoint { _, response, _ ->
                    response.status = 401
                    response.contentType = MediaType.APPLICATION_JSON_VALUE
                    response.characterEncoding = "UTF-8"
                    mapper.writeValue(response.writer, ApiError(401, "Требуется вход в систему"))
                }
                it.accessDeniedHandler { _, response, _ ->
                    response.status = 403
                    response.contentType = MediaType.APPLICATION_JSON_VALUE
                    response.characterEncoding = "UTF-8"
                    mapper.writeValue(response.writer, ApiError(403, "Недостаточно прав"))
                }
            }
        return http.build()
    }
}
