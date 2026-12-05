package ru.etu.library.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "users")
class User(
    @field:Column(nullable = false, unique = true)
    var email: String,

    @field:Column(nullable = false)
    var password: String,

    @field:Column(nullable = false)
    var firstName: String,

    @field:Column(nullable = false)
    var lastName: String,

    @field:Column(nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),
) {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set

    @field:OneToMany(mappedBy = "user", cascade = [CascadeType.ALL])
    var loans: MutableList<Loan> = mutableListOf()
        protected set
}
