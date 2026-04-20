package com.bank.account.api;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AccountDtos {
    public record BalanceRequest(@NotNull Long userId) {}
    public record BalanceResponse(Long userId, BigDecimal balance) {}
    public record UpdateProfileRequest(@NotNull Long userId, String fullName) {}
    public record CommonResponse(String message) {}
    public record TransactionView(Long id, Long fromUserId, Long toUserId, BigDecimal amount, String type, String status,
                                  String remark, LocalDateTime createdAt) {}
    public record HistoryResponse(Long userId, List<TransactionView> records) {}
}
