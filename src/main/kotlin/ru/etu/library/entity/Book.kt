package ru.etu.library.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDate

@Entity
@Table(name = "books")
class Book(
    @field:Column(nullable = false)
    var title: String,

    @field:Column(nullable = false)
    var isbn: String,

    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "author_id")
    var author: Author? = null,

    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "category_id")
    var category: Category? = null,

    var publicationDate: LocalDate? = null,

    @field:Column(nullable = false)
    var availableCopies: Int = 0,
) {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set
}
