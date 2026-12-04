package com.teena.library.service;

import com.teena.library.dto.Dtos.DashboardStats;
import com.teena.library.dto.Dtos.LoanResponse;
import com.teena.library.entity.*;
import com.teena.library.exception.BusinessRuleException;
import com.teena.library.exception.ResourceNotFoundException;
import com.teena.library.repository.BookRepository;
import com.teena.library.repository.LoanRepository;
import com.teena.library.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LoanService {
    private final LoanRepository loans;
    private final BookRepository books;
    private final MemberRepository members;
    private final int loanDays;
    private final int finePerDay;
    private final int maxBooks;

    public LoanService(LoanRepository loans, BookRepository books, MemberRepository members,
                       @Value("${library.loan-days:14}") int loanDays,
                       @Value("${library.fine-per-day:5}") int finePerDay,
                       @Value("${library.max-books-per-member:3}") int maxBooks) {
        this.loans = loans;
        this.books = books;
        this.members = members;
        this.loanDays = loanDays;
        this.finePerDay = finePerDay;
        this.maxBooks = maxBooks;
    }

    @Transactional
    public LoanResponse issue(Long bookId, Long memberId) {
        Book book = books.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        Member member = members.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));

        if (book.getAvailableCopies() < 1)
            throw new BusinessRuleException("No copies available for '" + book.getTitle() + "'");
        if (loans.countByMemberIdAndStatus(memberId, LoanStatus.ISSUED) >= maxBooks)
            throw new BusinessRuleException("Member already holds the maximum of " + maxBooks + " books");
        if (loans.existsByMemberIdAndBookIdAndStatus(memberId, bookId, LoanStatus.ISSUED))
            throw new BusinessRuleException("Member already has this book issued");

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setIssueDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(loanDays));
        return toResponse(loans.save(loan));
    }

    @Transactional
    public LoanResponse returnBook(Long loanId) {
        Loan loan = loans.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));
        if (loan.getStatus() == LoanStatus.RETURNED)
            throw new BusinessRuleException("Loan already returned");

        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        loan.setStatus(LoanStatus.RETURNED);
        loan.setFineAmount(calculateFine(loan.getDueDate(), today));
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return toResponse(loans.save(loan));
    }

    public BigDecimal calculateFine(LocalDate due, LocalDate end) {
        long late = Math.max(0, ChronoUnit.DAYS.between(due, end));
        return BigDecimal.valueOf(late * finePerDay);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> list(String status) {
        List<Loan> result;
        if (status == null || status.isBlank()) result = loans.findAllByOrderByIdDesc();
        else result = loans.findByStatusOrderByIdDesc(LoanStatus.valueOf(status.toUpperCase()));
        return result.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> overdue() {
        return loans.findByStatusAndDueDateBeforeOrderByDueDateAsc(LoanStatus.ISSUED, LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> byMember(Long memberId) {
        if (!members.existsById(memberId)) throw new ResourceNotFoundException("Member not found: " + memberId);
        return loans.findByMemberIdOrderByIdDesc(memberId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        return new DashboardStats(books.count(), books.sumTotalCopies(), books.sumAvailableCopies(),
                members.count(), loans.countByStatus(LoanStatus.ISSUED),
                loans.countByStatusAndDueDateBefore(LoanStatus.ISSUED, LocalDate.now()),
                loans.sumFinesCollected());
    }

    private LoanResponse toResponse(Loan l) {
        boolean issued = l.getStatus() == LoanStatus.ISSUED;
        boolean overdue = issued && LocalDate.now().isAfter(l.getDueDate());
        BigDecimal fine = issued ? calculateFine(l.getDueDate(), LocalDate.now()) : l.getFineAmount();
        return new LoanResponse(l.getId(), l.getBook().getId(), l.getBook().getTitle(),
                l.getMember().getId(), l.getMember().getName(), l.getIssueDate(), l.getDueDate(),
                l.getReturnDate(), l.getStatus().name(), overdue, fine);
    }
}
