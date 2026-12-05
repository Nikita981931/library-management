package ru.etu.library.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.LocalDate

@Entity
@Table(name = "authors")
class Author(
    @field:Column(nullable = false)
    var firstName: String,

    @field:Column(nullable = false)
    var lastName: String,

    var birthDate: LocalDate? = null,
    var biography: String? = null,
) {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set

    @field:OneToMany(mappedBy = "author", cascade = [CascadeType.ALL])
    var books: MutableList<Book> = mutableListOf()
        protected set
}
