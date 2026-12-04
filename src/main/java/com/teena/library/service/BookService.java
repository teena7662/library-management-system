package com.teena.library.service;

import com.teena.library.dto.Dtos.BookRequest;
import com.teena.library.entity.Book;
import com.teena.library.exception.BusinessRuleException;
import com.teena.library.exception.ResourceNotFoundException;
import com.teena.library.repository.BookRepository;
import com.teena.library.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
    private final BookRepository books;
    private final LoanRepository loans;

    public BookService(BookRepository books, LoanRepository loans) {
        this.books = books;
        this.loans = loans;
    }

    public Page<Book> search(String q, String genre, Pageable pageable) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        String g = (genre == null || genre.isBlank()) ? null : genre.trim();
        return books.search(query, g, pageable);
    }

    public Book get(Long id) {
        return books.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
    }

    @Transactional
    public Book create(BookRequest r) {
        if (books.existsByIsbn(r.isbn())) throw new BusinessRuleException("ISBN already exists: " + r.isbn());
        Book b = new Book();
        apply(b, r);
        b.setAvailableCopies(r.totalCopies());
        return books.save(b);
    }

    @Transactional
    public Book update(Long id, BookRequest r) {
        Book b = get(id);
        if (!b.getIsbn().equals(r.isbn()) && books.existsByIsbn(r.isbn()))
            throw new BusinessRuleException("ISBN already exists: " + r.isbn());
        int issued = b.getTotalCopies() - b.getAvailableCopies();
        if (r.totalCopies() < issued)
            throw new BusinessRuleException("Total copies cannot be less than copies currently issued (" + issued + ")");
        apply(b, r);
        b.setAvailableCopies(r.totalCopies() - issued);
        return books.save(b);
    }

    @Transactional
    public void delete(Long id) {
        Book b = get(id);
        if (loans.existsByBookId(id)) throw new BusinessRuleException("Book has loan history and cannot be deleted");
        books.delete(b);
    }

    private void apply(Book b, BookRequest r) {
        b.setTitle(r.title());
        b.setAuthor(r.author());
        b.setIsbn(r.isbn());
        b.setGenre(r.genre());
        b.setTotalCopies(r.totalCopies());
    }
}
