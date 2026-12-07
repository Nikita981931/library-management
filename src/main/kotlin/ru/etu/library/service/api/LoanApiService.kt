package ru.etu.library.service.api

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.dto.CreateLoanDTO
import ru.etu.library.dto.LoanDTO
import ru.etu.library.dto.toDTO
import ru.etu.library.entity.Loan
import ru.etu.library.entity.LoanStatus
import ru.etu.library.repository.BookRepository
import ru.etu.library.repository.LoanRepository
import ru.etu.library.repository.UserRepository

@Service
@Transactional(readOnly = true)
class LoanApiService(
    private val loanRepository: LoanRepository,
    private val bookRepository: BookRepository,
    private val userRepository: UserRepository,
) {
    fun findAll(): List<LoanDTO> = loanRepository.findAll().map { it.toDTO() }

    fun findById(id: Long): LoanDTO = getLoan(id).toDTO()

    @Transactional
    fun create(dto: CreateLoanDTO): LoanDTO {
        validateDates(dto)
        val bookId = requireNotNull(dto.bookId)
        val userId = requireNotNull(dto.userId)
        val book = bookRepository.findById(bookId).orElseThrow {
            InvalidReferenceException("Книга", bookId)
        }
        val user = userRepository.findById(userId).orElseThrow {
            InvalidReferenceException("Читатель", userId)
        }
        return loanRepository.save(
            Loan(book, user, requireNotNull(dto.loanDate), requireNotNull(dto.dueDate),
                dto.returnDate, requireNotNull(dto.status)),
        ).toDTO()
    }

    @Transactional
    fun update(id: Long, dto: CreateLoanDTO): LoanDTO {
        val loan = getLoan(id)
        validateDates(dto)
        val bookId = requireNotNull(dto.bookId)
        val userId = requireNotNull(dto.userId)
        loan.book = bookRepository.findById(bookId).orElseThrow {
            InvalidReferenceException("Книга", bookId)
        }
        loan.user = userRepository.findById(userId).orElseThrow {
            InvalidReferenceException("Читатель", userId)
        }
        loan.loanDate = requireNotNull(dto.loanDate)
        loan.dueDate = requireNotNull(dto.dueDate)
        loan.returnDate = dto.returnDate
        loan.status = requireNotNull(dto.status)
        return loanRepository.save(loan).toDTO()
    }

    @Transactional
    fun delete(id: Long) = loanRepository.delete(getLoan(id))

    private fun getLoan(id: Long): Loan = loanRepository.findById(id).orElseThrow {
        ResourceNotFoundException("Выдача", id)
    }

    private fun validateDates(dto: CreateLoanDTO) {
        val loanDate = requireNotNull(dto.loanDate)
        if (requireNotNull(dto.dueDate).isBefore(loanDate)) {
            throw InvalidLoanException("Срок возврата не может быть раньше даты выдачи")
        }
        if (dto.returnDate?.isBefore(loanDate) == true) {
            throw InvalidLoanException("Дата возврата не может быть раньше даты выдачи")
        }
        if ((dto.status == LoanStatus.RETURNED) != (dto.returnDate != null)) {
            throw InvalidLoanException("Дата возврата указывается только для состояния RETURNED")
        }
    }
}
