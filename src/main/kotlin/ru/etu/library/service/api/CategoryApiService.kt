package ru.etu.library.service.api

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.dto.CategoryDTO
import ru.etu.library.dto.CreateCategoryDTO
import ru.etu.library.dto.toDTO
import ru.etu.library.entity.Category
import ru.etu.library.repository.BookRepository
import ru.etu.library.repository.CategoryRepository

@Service
@Transactional(readOnly = true)
class CategoryApiService(
    private val categoryRepository: CategoryRepository,
    private val bookRepository: BookRepository,
) {
    fun findAll(): List<CategoryDTO> = categoryRepository.findAll().map { it.toDTO() }

    fun findById(id: Long): CategoryDTO = getCategory(id).toDTO()

    @Transactional
    fun create(dto: CreateCategoryDTO): CategoryDTO = categoryRepository.save(
        Category(requireNotNull(dto.name), dto.description),
    ).toDTO()

    @Transactional
    fun update(id: Long, dto: CreateCategoryDTO): CategoryDTO {
        val category = getCategory(id)
        category.name = requireNotNull(dto.name)
        category.description = dto.description
        return categoryRepository.save(category).toDTO()
    }

    @Transactional
    fun delete(id: Long) {
        val category = getCategory(id)
        if (bookRepository.findByCategoryId(id).isNotEmpty()) {
            throw ApiConflictException("Нельзя удалить категорию, пока существуют её книги")
        }
        categoryRepository.delete(category)
    }

    private fun getCategory(id: Long): Category = categoryRepository.findById(id).orElseThrow {
        ResourceNotFoundException("Категория", id)
    }
}
