package com.bank.transaction.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransactionDtos {
    public record TransferRequest(
            @NotBlank String fromCardNo,
            @NotBlank String pin,
            @NotBlank String toCardNo,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String remark
    ) {}

    public record PayRequest(
            @NotBlank String cardNo,
            @NotBlank String pin,
            @NotNull Long merchantId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String remark
    ) {}

    public record TxnResponse(String message, Long transactionId) {}
}
