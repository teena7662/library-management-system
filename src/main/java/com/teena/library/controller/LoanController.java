package com.teena.library.controller;

import com.teena.library.dto.Dtos.DashboardStats;
import com.teena.library.dto.Dtos.IssueRequest;
import com.teena.library.dto.Dtos.LoanResponse;
import com.teena.library.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class LoanController {
    private final LoanService service;

    public LoanController(LoanService service) { this.service = service; }

    @PostMapping("/loans/issue")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse issue(@Valid @RequestBody IssueRequest r) { return service.issue(r.bookId(), r.memberId()); }

    @PostMapping("/loans/{id}/return")
    public LoanResponse returnBook(@PathVariable Long id) { return service.returnBook(id); }

    @GetMapping("/loans")
    public List<LoanResponse> list(@RequestParam(required = false) String status) { return service.list(status); }

    @GetMapping("/loans/overdue")
    public List<LoanResponse> overdue() { return service.overdue(); }

    @GetMapping("/dashboard")
    public DashboardStats dashboard() { return service.stats(); }
}
