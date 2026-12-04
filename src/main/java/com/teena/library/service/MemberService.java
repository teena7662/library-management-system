package com.teena.library.service;

import com.teena.library.dto.Dtos.MemberRequest;
import com.teena.library.entity.LoanStatus;
import com.teena.library.entity.Member;
import com.teena.library.exception.BusinessRuleException;
import com.teena.library.exception.ResourceNotFoundException;
import com.teena.library.repository.LoanRepository;
import com.teena.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MemberService {
    private final MemberRepository members;
    private final LoanRepository loans;

    public MemberService(MemberRepository members, LoanRepository loans) {
        this.members = members;
        this.loans = loans;
    }

    public List<Member> all() { return members.findAll(); }

    public Member get(Long id) {
        return members.findById(id).orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
    }

    @Transactional
    public Member create(MemberRequest r) {
        if (members.existsByEmail(r.email())) throw new BusinessRuleException("Email already registered: " + r.email());
        Member m = new Member();
        m.setName(r.name());
        m.setEmail(r.email());
        m.setPhone(r.phone());
        return members.save(m);
    }

    @Transactional
    public Member update(Long id, MemberRequest r) {
        Member m = get(id);
        if (!m.getEmail().equalsIgnoreCase(r.email()) && members.existsByEmail(r.email()))
            throw new BusinessRuleException("Email already registered: " + r.email());
        m.setName(r.name());
        m.setEmail(r.email());
        m.setPhone(r.phone());
        return members.save(m);
    }

    @Transactional
    public void delete(Long id) {
        Member m = get(id);
        if (loans.existsByMemberIdAndStatus(id, LoanStatus.ISSUED))
            throw new BusinessRuleException("Member still holds issued books");
        if (loans.existsByMemberId(id))
            throw new BusinessRuleException("Member has loan history and cannot be deleted");
        members.delete(m);
    }
}
