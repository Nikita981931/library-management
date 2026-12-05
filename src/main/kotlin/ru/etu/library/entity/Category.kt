package ru.etu.library.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

@Entity
@Table(name = "categories")
class Category(
    @field:Column(nullable = false, unique = true)
    var name: String,

    var description: String? = null,
) {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set

    @field:OneToMany(mappedBy = "category", cascade = [CascadeType.ALL])
    var books: MutableList<Book> = mutableListOf()
        protected set
}
