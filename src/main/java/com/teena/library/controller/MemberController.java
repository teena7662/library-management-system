package com.teena.library.controller;

import com.teena.library.dto.Dtos.LoanResponse;
import com.teena.library.dto.Dtos.MemberRequest;
import com.teena.library.entity.Member;
import com.teena.library.service.LoanService;
import com.teena.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;
    private final LoanService loanService;

    public MemberController(MemberService service, LoanService loanService) {
        this.service = service;
        this.loanService = loanService;
    }

    @GetMapping
    public List<Member> all() { return service.all(); }

    @GetMapping("/{id}")
    public Member get(@PathVariable Long id) { return service.get(id); }

    @GetMapping("/{id}/loans")
    public List<LoanResponse> loans(@PathVariable Long id) { return loanService.byMember(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member create(@Valid @RequestBody MemberRequest r) { return service.create(r); }

    @PutMapping("/{id}")
    public Member update(@PathVariable Long id, @Valid @RequestBody MemberRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
