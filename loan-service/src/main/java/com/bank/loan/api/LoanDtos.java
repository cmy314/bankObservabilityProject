package com.bank.loan.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class LoanDtos {
    public record CreditLimitRequest(@NotBlank String cardNo, @NotBlank String pin) {}

    public record CreditLimitResponse(
            String cardNo,
            String userId,
            BigDecimal creditLimit,
            BigDecimal usedAmount,
            BigDecimal availableAmount,
            String creditLevel,
            BigDecimal annualRate
    ) {}

    public record BorrowRequest(
            @NotBlank String cardNo,
            @NotBlank String pin,
            @NotNull @Min(1) BigDecimal amount,
            @NotBlank String purpose,
            @Min(1) Integer months
    ) {}

    public record BorrowResponse(
            String message,
            Long loanId,
            BigDecimal remainingLimit,
            BigDecimal approvedAmount,
            BigDecimal interestRate,
            String status
    ) {}

    public record RepaymentPlanRequest(@NotBlank String cardNo, @NotBlank String pin) {}

    public record RepaymentItem(
            Long loanId,
            Integer period,
            BigDecimal principal,
            BigDecimal interest,
            BigDecimal totalPayment,
            String dueDate,
            String status
    ) {}

    public record RepaymentPlanResponse(String cardNo, String userId, List<RepaymentItem> plans) {}
}
