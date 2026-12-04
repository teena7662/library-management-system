package com.teena.library.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class Dtos {
    private Dtos() {}

    public record BookRequest(
            @NotBlank String title,
            @NotBlank String author,
            @NotBlank @Size(min = 10, max = 20) String isbn,
            String genre,
            @Min(1) int totalCopies) {}

    public record MemberRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            String phone) {}

    public record IssueRequest(@NotNull Long bookId, @NotNull Long memberId) {}

    public record LoanResponse(
            Long id, Long bookId, String bookTitle, Long memberId, String memberName,
            LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
            String status, boolean overdue, BigDecimal fine) {}

    public record DashboardStats(
            long totalTitles, long totalCopies, long availableCopies, long totalMembers,
            long activeLoans, long overdueLoans, BigDecimal finesCollected) {}
}
