package ru.etu.library.config

import jakarta.persistence.EntityManager
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.core.annotation.Order
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.repository.UserRepository

@Component
@Order(0)
@ConditionalOnProperty(name = ["app.password-migration.enabled"], havingValue = "true", matchIfMissing = true)
class PasswordMigration(
    private val userRepository: UserRepository,
    private val encoder: PasswordEncoder,
    private val entityManager: EntityManager,
) : CommandLineRunner {
    @Transactional
    override fun run(vararg args: String) {
        entityManager.createNativeQuery("SELECT 1 FROM pg_advisory_xact_lock(5302026)").singleResult
        val bcrypt = Regex("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}")
        var changed = 0
        userRepository.findAll().forEach { user ->
            if (!bcrypt.matches(user.password)) {
                user.password = encoder.encode(user.password)
                changed++
            }
        }
        LoggerFactory.getLogger(javaClass).info("Пароли переведены в BCrypt: {}", changed)
    }
}
