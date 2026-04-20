package com.bank.transaction.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransactionDtos {
    public record TransferRequest(@NotNull Long fromUserId, @NotNull Long toUserId, @NotNull @DecimalMin("0.01") BigDecimal amount, String remark) {}
    public record PayRequest(@NotNull Long userId, @NotNull @DecimalMin("0.01") BigDecimal amount, String remark) {}
    public record RefundRequest(@NotNull Long userId, @NotNull @DecimalMin("0.01") BigDecimal amount, String remark) {}
    public record TxnResponse(String message, Long transactionId) {}
}
