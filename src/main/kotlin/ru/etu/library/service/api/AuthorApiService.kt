package ru.etu.library.service.api

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.dto.AuthorDTO
import ru.etu.library.dto.CreateAuthorDTO
import ru.etu.library.dto.toDTO
import ru.etu.library.entity.Author
import ru.etu.library.repository.AuthorRepository
import ru.etu.library.repository.BookRepository

@Service
@Transactional(readOnly = true)
class AuthorApiService(
    private val authorRepository: AuthorRepository,
    private val bookRepository: BookRepository,
) {
    fun findAll(): List<AuthorDTO> = authorRepository.findAll().map { it.toDTO() }

    fun findById(id: Long): AuthorDTO = getAuthor(id).toDTO()

    @Transactional
    fun create(dto: CreateAuthorDTO): AuthorDTO = authorRepository.save(
        Author(requireNotNull(dto.firstName), requireNotNull(dto.lastName), dto.birthDate, dto.biography),
    ).toDTO()

    @Transactional
    fun update(id: Long, dto: CreateAuthorDTO): AuthorDTO {
        val author = getAuthor(id)
        author.firstName = requireNotNull(dto.firstName)
        author.lastName = requireNotNull(dto.lastName)
        author.birthDate = dto.birthDate
        author.biography = dto.biography
        return authorRepository.save(author).toDTO()
    }

    @Transactional
    fun delete(id: Long) {
        val author = getAuthor(id)
        if (bookRepository.findByAuthorId(id).isNotEmpty()) {
            throw ApiConflictException("Нельзя удалить автора, пока существуют его книги")
        }
        authorRepository.delete(author)
    }

    private fun getAuthor(id: Long): Author = authorRepository.findById(id).orElseThrow {
        ResourceNotFoundException("Автор", id)
    }
}
