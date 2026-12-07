package ru.etu.library.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import ru.etu.library.entity.User

@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): User?

    fun findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
        firstName: String,
        lastName: String,
    ): List<User>

    fun existsByEmail(email: String): Boolean

    @Query(
        "SELECT DISTINCT u FROM User u JOIN u.loans l " +
            "WHERE l.status = ru.etu.library.entity.LoanStatus.ACTIVE",
    )
    fun findUsersWithActiveLoans(): List<User>
}
