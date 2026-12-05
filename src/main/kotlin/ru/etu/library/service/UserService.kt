package ru.etu.library.service

import ru.etu.library.entity.User

interface UserService {
    fun findAll(): List<User>
    fun findById(id: Long): User?
    fun save(user: User): User
    fun deleteById(id: Long)
    fun findByEmail(email: String): User?
}
