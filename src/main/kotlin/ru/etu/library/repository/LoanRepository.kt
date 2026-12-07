package ru.etu.library.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.etu.library.entity.Loan
import ru.etu.library.entity.LoanStatus
import java.time.LocalDateTime

@Repository
interface LoanRepository : JpaRepository<Loan, Long> {
    fun findByUserId(userId: Long): List<Loan>
    fun findByUserIdAndStatus(userId: Long, status: LoanStatus): List<Loan>
    fun findByBookId(bookId: Long): List<Loan>
    fun findByStatus(status: LoanStatus): List<Loan>

    @Query(
        "SELECT l FROM Loan l WHERE l.dueDate < :currentDate " +
            "AND l.status = ru.etu.library.entity.LoanStatus.ACTIVE",
    )
    fun findOverdueLoans(@Param("currentDate") currentDate: LocalDateTime): List<Loan>

    @Query(
        "SELECT l FROM Loan l WHERE l.book.id = :bookId AND l.user.id = :userId " +
            "AND l.status = ru.etu.library.entity.LoanStatus.ACTIVE",
    )
    fun findActiveLoanByBookAndUser(
        @Param("bookId") bookId: Long,
        @Param("userId") userId: Long,
    ): Loan?
}
