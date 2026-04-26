package com.bank.account.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AccountDtos {
    public record CardAuth(@NotBlank String cardNo, @NotBlank String pin) {}

    public record BalanceRequest(@NotBlank String cardNo, @NotBlank String pin) {}

    public record BalanceResponse(String cardNo, Long userId, BigDecimal balance) {}

    public record HistoryRequest(@NotBlank String cardNo, @NotBlank String pin) {}

    public record ProfileQueryRequest(@NotNull Long userId) {}

    public record UserIdCardsRequest(@NotNull Long userId) {}

    public record CardOption(String cardNo) {}

    public record IdNumberCardsResponse(List<CardOption> cards) {}

    public record ProfileResponse(
            String fullName,
            String idNumber,
            String idType,
            String phone,
            String address,
            String nationality,
            String gender,
            LocalDate idExpiry,
            String occupation,
            List<CardOption> boundCards
    ) {}

    public record UpdateProfileRequest(
            @NotNull Long userId,
            @NotBlank String phone,
            @NotBlank String address,
            @NotBlank String nationality,
            @NotBlank String gender,
            @NotNull LocalDate idExpiry,
            @NotBlank String occupation
    ) {}

    public record CommonResponse(String message) {}
    public record TransactionView(
            Long id,
            Long fromUserId,
            Long toUserId,
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String type,
            String status,
            String remark,
            LocalDateTime createdAt) {}
    public record HistoryResponse(String cardNo, Long userId, List<TransactionView> records) {}
}
