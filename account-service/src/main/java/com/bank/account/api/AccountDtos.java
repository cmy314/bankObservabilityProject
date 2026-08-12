package com.bank.account.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AccountDtos {
    public record CardAuth(@NotBlank String cardNo, @NotBlank String pin) {}

    public record BalanceRequest(
            @NotBlank String cardNo,
            @NotBlank String pin,
            String workloadProfile
    ) {}

    /** bizUserId 为客户号，对应 {@code users.user_id}（10 位） */
    public record BalanceResponse(String cardNo, String bizUserId, BigDecimal balance) {}

    public record HistoryRequest(
            @NotBlank String cardNo,
            @NotBlank String pin,
            String workloadProfile
    ) {}

    public record ProfileQueryRequest(
            @NotBlank @Pattern(regexp = "\\d{10}", message = "bizUserId 须为 10 位数字客户号") String bizUserId
    ) {}

    public record UserIdCardsRequest(
            @NotBlank @Pattern(regexp = "\\d{10}", message = "bizUserId 须为 10 位数字客户号") String bizUserId
    ) {}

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
            @NotBlank @Pattern(regexp = "\\d{10}", message = "bizUserId 须为 10 位数字客户号") String bizUserId,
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
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String type,
            String status,
            String remark,
            LocalDateTime createdAt) {}
    public record HistoryResponse(String cardNo, String bizUserId, List<TransactionView> records) {}
}
