package ru.etu.library.service

import ru.etu.library.entity.Book

interface BookService {
    fun findAll(): List<Book>
    fun findById(id: Long): Book?
    fun save(book: Book): Book
    fun deleteById(id: Long)
    fun findByTitleContaining(title: String): List<Book>
    fun findByAuthorId(authorId: Long): List<Book>
    fun findAvailableBooks(): List<Book>
    fun findByIsbn(isbn: String): Book?
    fun findOverdueBooks(): List<Book>
}
