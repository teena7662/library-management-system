package com.teena.library.repository;

import com.teena.library.entity.Loan;
import com.teena.library.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByMemberIdAndStatus(Long memberId, LoanStatus status);
    boolean existsByMemberIdAndBookIdAndStatus(Long memberId, Long bookId, LoanStatus status);
    boolean existsByBookId(Long bookId);
    boolean existsByMemberIdAndStatus(Long memberId, LoanStatus status);
    boolean existsByMemberId(Long memberId);
    long countByStatus(LoanStatus status);
    long countByStatusAndDueDateBefore(LoanStatus status, LocalDate date);
    List<Loan> findByStatusOrderByIdDesc(LoanStatus status);
    List<Loan> findByStatusAndDueDateBeforeOrderByDueDateAsc(LoanStatus status, LocalDate date);
    List<Loan> findByMemberIdOrderByIdDesc(Long memberId);
    List<Loan> findAllByOrderByIdDesc();

    @Query("select coalesce(sum(l.fineAmount), 0) from Loan l where l.status = com.teena.library.entity.LoanStatus.RETURNED")
    BigDecimal sumFinesCollected();
}
