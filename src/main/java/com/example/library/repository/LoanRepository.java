package com.example.library.repository;

import com.example.library.entity.Loan;
import com.example.library.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserId(Long userId);
    List<Loan> findByUserIdAndStatus(Long userId, LoanStatus status);
    List<Loan> findByBookId(Long bookId);
    List<Loan> findByStatus(LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.dueDate < :currentDate AND l.status = com.example.library.entity.LoanStatus.ACTIVE")
    List<Loan> findOverdueLoans(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT l FROM Loan l WHERE l.book.id = :bookId AND l.user.id = :userId AND l.status = com.example.library.entity.LoanStatus.ACTIVE")
    Optional<Loan> findActiveLoanByBookAndUser(@Param("bookId") Long bookId, @Param("userId") Long userId);
}