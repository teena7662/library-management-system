package com.teena.library.service;

import com.teena.library.dto.Dtos.LoanResponse;
import com.teena.library.entity.*;
import com.teena.library.exception.BusinessRuleException;
import com.teena.library.repository.BookRepository;
import com.teena.library.repository.LoanRepository;
import com.teena.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LoanServiceTest {
    @Mock LoanRepository loans;
    @Mock BookRepository books;
    @Mock MemberRepository members;
    LoanService service;
    Book book;
    Member member;

    @BeforeEach
    void setUp() {
        service = new LoanService(loans, books, members, 14, 5, 3);
        book = new Book();
        book.setId(1L); book.setTitle("Clean Code"); book.setTotalCopies(2); book.setAvailableCopies(2);
        member = new Member();
        member.setId(1L); member.setName("Teena");
        when(books.findById(1L)).thenReturn(Optional.of(book));
        when(members.findById(1L)).thenReturn(Optional.of(member));
        when(loans.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void issueReducesAvailableCopiesAndSetsDueDate() {
        LoanResponse r = service.issue(1L, 1L);
        assertEquals(1, book.getAvailableCopies());
        assertEquals(LocalDate.now().plusDays(14), r.dueDate());
        assertEquals("ISSUED", r.status());
    }

    @Test
    void issueFailsWhenNoCopiesAvailable() {
        book.setAvailableCopies(0);
        assertThrows(BusinessRuleException.class, () -> service.issue(1L, 1L));
    }

    @Test
    void issueFailsWhenMemberHasMaximumBooks() {
        when(loans.countByMemberIdAndStatus(1L, LoanStatus.ISSUED)).thenReturn(3L);
        assertThrows(BusinessRuleException.class, () -> service.issue(1L, 1L));
    }

    @Test
    void returnChargesFinePerOverdueDay() {
        Loan loan = new Loan();
        loan.setId(9L); loan.setBook(book); loan.setMember(member);
        loan.setIssueDate(LocalDate.now().minusDays(17));
        loan.setDueDate(LocalDate.now().minusDays(3));
        book.setAvailableCopies(1);
        when(loans.findById(9L)).thenReturn(Optional.of(loan));

        LoanResponse r = service.returnBook(9L);

        assertEquals(new BigDecimal("15"), r.fine());
        assertEquals(2, book.getAvailableCopies());
        assertEquals("RETURNED", r.status());
    }

    @Test
    void returnOnTimeHasNoFine() {
        assertEquals(BigDecimal.valueOf(0), service.calculateFine(LocalDate.now(), LocalDate.now()));
    }
}
