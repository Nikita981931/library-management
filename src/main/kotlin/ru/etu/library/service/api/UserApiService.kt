package ru.etu.library.service.api

import org.springframework.stereotype.Service
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.dto.CreateUserDTO
import ru.etu.library.dto.UpdateUserDTO
import ru.etu.library.dto.UserDTO
import ru.etu.library.dto.toDTO
import ru.etu.library.entity.User
import ru.etu.library.repository.LoanRepository
import ru.etu.library.service.UserService

@Service
@Transactional(readOnly = true)
class UserApiService(
    private val userService: UserService,
    private val loanRepository: LoanRepository,
    private val passwordEncoder: PasswordEncoder,
) {
    fun findAll(): List<UserDTO> = userService.findAll().map { it.toDTO() }

    fun findById(id: Long): UserDTO = getUser(id).toDTO()

    fun findByEmail(email: String): UserDTO =
        userService.findByEmail(email)?.toDTO()
            ?: throw ResourceNotFoundException("Читатель", email)

    @Transactional
    fun create(dto: CreateUserDTO): UserDTO = userService.save(
        User(
            requireNotNull(dto.email), passwordEncoder.encode(requireNotNull(dto.password)),
            requireNotNull(dto.firstName), requireNotNull(dto.lastName),
        ),
    ).toDTO()

    @Transactional
    fun update(id: Long, dto: UpdateUserDTO): UserDTO {
        val user = getUser(id)
        user.email = requireNotNull(dto.email)
        user.firstName = requireNotNull(dto.firstName)
        user.lastName = requireNotNull(dto.lastName)
        dto.password?.let {
            if (it.isBlank()) throw IllegalArgumentException("Новый пароль не должен быть пустым")
            user.password = passwordEncoder.encode(it)
        }
        return userService.save(user).toDTO()
    }

    @Transactional
    fun delete(id: Long) {
        getUser(id)
        if (loanRepository.findByUserId(id).isNotEmpty()) {
            throw ApiConflictException("Нельзя удалить читателя, для которого существуют выдачи")
        }
        userService.deleteById(id)
    }

    private fun getUser(id: Long): User =
        userService.findById(id) ?: throw ResourceNotFoundException("Читатель", id)
}
