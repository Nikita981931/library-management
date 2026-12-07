package ru.etu.library.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.etu.library.entity.Category

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {
    fun findByName(name: String): Category?
    fun findByNameContainingIgnoreCase(name: String): List<Category>
    fun existsByName(name: String): Boolean
}
