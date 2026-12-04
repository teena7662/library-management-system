package com.teena.library.controller;

import com.teena.library.dto.Dtos.BookRequest;
import com.teena.library.entity.Book;
import com.teena.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService service;

    public BookController(BookService service) { this.service = service; }

    @GetMapping
    public Page<Book> search(@RequestParam(required = false) String q,
                             @RequestParam(required = false) String genre,
                             @PageableDefault(size = 10, sort = "title") Pageable pageable) {
        return service.search(q, genre, pageable);
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable Long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody BookRequest r) { return service.create(r); }

    @PutMapping("/{id}")
    public Book update(@PathVariable Long id, @Valid @RequestBody BookRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
