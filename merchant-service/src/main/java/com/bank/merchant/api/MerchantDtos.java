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

    public record OnboardResponse(Long merchantId, String merchantName, String status, String category, String contact, String phone) {}

    public record RateConfigRequest(@NotNull Long merchantId, @NotNull @Min(0) BigDecimal feeRate) {}

    public record RateConfigResponse(Long merchantId, BigDecimal feeRate, String message) {}

    public record SettlementRequest(@NotNull Long merchantId, @NotNull @Min(1) BigDecimal amount) {}

    public record SettlementResponse(Long merchantId, BigDecimal settleAmount, String cycle, String status, BigDecimal feeDeducted) {}

    public record MerchantRow(Long merchantId, String merchantName, String category, BigDecimal feeRate, String status, String contact, String phone) {}

    public record MerchantListResponse(List<MerchantRow> merchants) {}

    public record RateTableRequest(@NotNull Long merchantId) {}

    public record RateRow(String transactionType, String rateType, BigDecimal rateValue) {}

    public record RateTableResponse(Long merchantId, List<RateRow> rates) {}

    public record SettlementOverviewRequest(@NotNull Long merchantId) {}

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

    /** 交易服务调用：记录一笔支付，用于与清算总览联动（演示用内存账本） */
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
