package com.teena.library.config;

import com.teena.library.entity.*;
import com.teena.library.repository.BookRepository;
import com.teena.library.repository.LoanRepository;
import com.teena.library.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Loads demo data on first start so the API has something to show immediately. */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {
    private static final int LOAN_DAYS = 14, FINE = 5;
    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;

    public DataSeeder(BookRepository books, MemberRepository members, LoanRepository loans) {
        this.books = books;
        this.members = members;
        this.loans = loans;
    }

    @Override
    public void run(String... args) {
        if (books.count() > 0) return;

        List<Book> b = books.saveAll(List.of(
            book("Clean Code", "Robert C. Martin", "9780132350884", "Programming", 4),
            book("Effective Java", "Joshua Bloch", "9780134685991", "Programming", 3),
            book("Head First Java", "Kathy Sierra", "9780596009205", "Programming", 5),
            book("Introduction to Algorithms", "Thomas H. Cormen", "9780262046305", "Computer Science", 3),
            book("Database System Concepts", "Abraham Silberschatz", "9780078022159", "Computer Science", 2),
            book("Operating System Concepts", "Abraham Silberschatz", "9781119800361", "Computer Science", 3),
            book("Design Patterns", "Erich Gamma", "9780201633610", "Programming", 2),
            book("The Pragmatic Programmer", "Andrew Hunt", "9780135957059", "Programming", 3),
            book("Wings of Fire", "A. P. J. Abdul Kalam", "9788173711466", "Biography", 4),
            book("The Alchemist", "Paulo Coelho", "9780062315007", "Fiction", 5),
            book("Atomic Habits", "James Clear", "9780735211292", "Self-Help", 4),
            book("Sapiens", "Yuval Noah Harari", "9780062316097", "History", 3)));

        List<Member> m = members.saveAll(List.of(
            member("Aarav Sharma", "aarav@example.com", "9810000001"),
            member("Priya Verma", "priya@example.com", "9810000002"),
            member("Rohan Gupta", "rohan@example.com", "9810000003"),
            member("Sneha Patel", "sneha@example.com", "9810000004"),
            member("Karan Singh", "karan@example.com", "9810000005"),
            member("Ananya Iyer", "ananya@example.com", "9810000006")));

        // book index, member index, days ago issued, days ago returned (null = still issued)
        Object[][] data = {
            {0, 0, 20, 6}, {1, 1, 18, 4}, {2, 0, 8, null}, {8, 2, 5, null},
            {3, 3, 16, 2}, {9, 4, 3, null}, {10, 5, 10, null}, {2, 1, 22, 9},
            {7, 2, 2, null}, {11, 3, 1, null}, {1, 4, 6, null}, {5, 5, 30, 20},
            {0, 3, 25, null}, {4, 1, 21, null}
        };
        for (Object[] d : data) {
            Book bk = b.get((int) d[0]);
            Loan l = new Loan();
            l.setBook(bk);
            l.setMember(m.get((int) d[1]));
            l.setIssueDate(LocalDate.now().minusDays((int) d[2]));
            l.setDueDate(l.getIssueDate().plusDays(LOAN_DAYS));
            if (d[3] == null) {
                bk.setAvailableCopies(bk.getAvailableCopies() - 1);
            } else {
                LocalDate ret = LocalDate.now().minusDays((int) d[3]);
                l.setReturnDate(ret);
                l.setStatus(LoanStatus.RETURNED);
                l.setFineAmount(BigDecimal.valueOf(Math.max(0, ChronoUnit.DAYS.between(l.getDueDate(), ret)) * FINE));
            }
            loans.save(l);
        }
        books.saveAll(b);
    }

    private Book book(String t, String a, String isbn, String g, int copies) {
        Book x = new Book();
        x.setTitle(t); x.setAuthor(a); x.setIsbn(isbn); x.setGenre(g);
        x.setTotalCopies(copies); x.setAvailableCopies(copies);
        return x;
    }

    private Member member(String n, String e, String p) {
        Member x = new Member();
        x.setName(n); x.setEmail(e); x.setPhone(p);
        return x;
    }
}
