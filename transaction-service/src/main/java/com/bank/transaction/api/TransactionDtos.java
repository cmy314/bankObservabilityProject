package com.bank.transaction.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public class TransactionDtos {
    public record TransferRequest(
            @NotBlank String fromCardNo,
            @NotBlank String pin,
            @NotBlank String toCardNo,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String remark,
            /** 压测可选：INTRA_TRANSFER / CROSS_TRANSFER / DEGRADED 等，空则不加延迟 */
            String workloadProfile
    ) {}

    public record PayRequest(
            @NotBlank String cardNo,
            @NotBlank String pin,
            @NotNull Long merchantId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String remark,
            /** 压测可选：PAYMENT / DEGRADED 等，空则不加延迟 */
            String workloadProfile
    ) {}

    /**
     * 他行/外部预付卡转入本行收款账户：不校验预付卡是否在本行开户，仅记入流水备注；
     * 收款卡须为当前登录客户（{@code bizUserId}，对应 {@code users.user_id}）名下账户。
     */
    public record RechargeRequest(
            @NotBlank String prepaidCardNo,
            @NotBlank @Pattern(regexp = "\\d{10}", message = "bizUserId 须为 10 位数字客户号") String bizUserId,
            @NotBlank String toCardNo,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String remark,
            String workloadProfile
    ) {}

    public record TxnResponse(String message, Long transactionId) {}
}
