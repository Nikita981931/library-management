package ru.etu.library.service.impl

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.entity.User
import ru.etu.library.repository.UserRepository
import ru.etu.library.service.UserService

@Service
@Transactional(readOnly = true)
class UserServiceImpl(private val userRepository: UserRepository) : UserService {
    override fun findAll(): List<User> = userRepository.findAll()

    override fun findById(id: Long): User? = userRepository.findById(id).orElse(null)

    @Transactional
    override fun save(user: User): User = userRepository.save(user)

    @Transactional
    override fun deleteById(id: Long) = userRepository.deleteById(id)

    override fun findByEmail(email: String): User? = userRepository.findByEmail(email)
}
