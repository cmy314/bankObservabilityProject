package com.bank.report.api;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;

public class ReportDtos {
    public record EodRequest(@NotBlank String date) {}

    public record EodSummary(long totalTransactions, BigDecimal totalAmount, long exceptionCount, String status) {}

    public record EodChannelRow(String channel, long totalCount, BigDecimal totalAmount, long successCount, long failCount, String status) {}

    public record EodReportResponse(String reportType, String generatedAt, String date, EodSummary summary, List<EodChannelRow> records) {}

    public record RegulatoryReportRow(String id, String type, String period, String status, String submitTime) {}

    public record RegulatoryReportResponse(String reportType, String generatedAt, List<RegulatoryReportRow> reports) {}

    public record OperationSummary(long activeUsers, BigDecimal transactionAmount, BigDecimal growthRate, BigDecimal revenue) {}

    public record OperationDetailRow(String date, long newUsers, long transactions, BigDecimal amount, BigDecimal revenue) {}

    public record OperationReportResponse(
            String reportType,
            String generatedAt,
            OperationSummary summary,
            List<OperationDetailRow> details
    ) {}
}
