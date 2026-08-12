package com.bank.merchant.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class MerchantDtos {
    public record OnboardRequest(
            @NotBlank String merchantName,
            @NotBlank String category,
            String contact,
            String phone
    ) {
        public OnboardRequest {
            contact = contact == null ? "" : contact;
            phone = phone == null ? "" : phone;
        }
    }

    public record OnboardResponse(
            Long merchantId,
            String merchantCode,
            String merchantName,
            String status,
            String category,
            String contact,
            String phone
    ) {}

    /** merchantId 可为内部主键（数字字符串）或业务商户号（如 M00001001） */
    public record RateConfigRequest(@NotBlank String merchantId, @NotNull @Min(0) BigDecimal feeRate) {}

    public record RateConfigResponse(Long merchantId, BigDecimal feeRate, String message) {}

    public record SettlementRequest(@NotBlank String merchantId, @NotNull @Min(1) BigDecimal amount) {}

    public record SettlementResponse(Long merchantId, BigDecimal settleAmount, String cycle, String status, BigDecimal feeDeducted) {}

    public record MerchantRow(
            Long merchantId,
            String merchantCode,
            String merchantName,
            String category,
            BigDecimal feeRate,
            String status,
            String contact,
            String phone
    ) {}

    public record MerchantListResponse(List<MerchantRow> merchants) {}

    public record RateTableRequest(@NotBlank String merchantId) {}

    public record RateRow(String transactionType, String rateType, BigDecimal rateValue) {}

    public record RateTableResponse(Long merchantId, List<RateRow> rates) {}

    public record SettlementOverviewRequest(@NotBlank String merchantId) {}

    public record SettlementLedgerRow(
            String id,
            Long merchantId,
            BigDecimal amount,
            BigDecimal fee,
            String status,
            String createTime,
            String remark
    ) {
        public SettlementLedgerRow {
            remark = remark == null ? "" : remark;
        }
    }

    public record SettlementOverviewResponse(
            Long merchantId,
            BigDecimal pendingAmount,
            BigDecimal settledAmount,
            BigDecimal frozenAmount,
            long settlementCount,
            List<SettlementLedgerRow> records
    ) {}

    /** 交易服务回调：按库内费率试算手续费；清算总览以 transactions 流水为准 */
    public record RecordPaymentRequest(
            @NotNull Long merchantId,
            @NotNull @Min(1) BigDecimal amount,
            @NotNull Long transactionId,
            String remark
    ) {
        public RecordPaymentRequest {
            remark = remark == null ? "" : remark;
        }
    }

    public record RecordPaymentResponse(Long merchantId, Long transactionId, BigDecimal amount, BigDecimal fee, String message) {}
}
