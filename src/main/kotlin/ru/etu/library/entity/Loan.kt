package ru.etu.library.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "loans")
class Loan(
    @field:ManyToOne(fetch = FetchType.LAZY, optional = false)
    @field:JoinColumn(name = "book_id", nullable = false)
    var book: Book,

    @field:ManyToOne(fetch = FetchType.LAZY, optional = false)
    @field:JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @field:Column(nullable = false)
    var loanDate: LocalDateTime,

    @field:Column(nullable = false)
    var dueDate: LocalDateTime,

    var returnDate: LocalDateTime? = null,

    @field:Enumerated(EnumType.STRING)
    @field:Column(nullable = false)
    var status: LoanStatus = LoanStatus.ACTIVE,
) {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set
}
