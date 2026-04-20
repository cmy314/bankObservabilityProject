package com.bank.report.dao;

import com.bank.report.api.ReportDtos;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ReportDaoImpl extends ReportDao {
    @Override
    public ReportDtos.EodReportResponse buildEod(String date) {
        ReportDtos.EodSummary summary = new ReportDtos.EodSummary(
                18320L,
                new BigDecimal("12500000.00"),
                2L,
                "BALANCED"
        );
        List<ReportDtos.EodChannelRow> rows = List.of(
                new ReportDtos.EodChannelRow("APP", 10234L, new BigDecimal("6820000.00"), 10190L, 44L, "SUCCESS"),
                new ReportDtos.EodChannelRow("网银", 4521L, new BigDecimal("3560000.00"), 4510L, 11L, "SUCCESS"),
                new ReportDtos.EodChannelRow("柜面", 3565L, new BigDecimal("2120000.00"), 3560L, 5L, "PENDING")
        );
        return new ReportDtos.EodReportResponse("日终对账", LocalDateTime.now().toString(), date, summary, rows);
    }

    @Override
    public ReportDtos.RegulatoryReportResponse buildRegulatory() {
        List<ReportDtos.RegulatoryReportRow> reports = List.of(
                new ReportDtos.RegulatoryReportRow("RPT-AML-202601", "AML", "2026-01", "已报送", "2026-01-15 10:30"),
                new ReportDtos.RegulatoryReportRow("RPT-LT-202601", "LARGE_TRANSACTION", "2026-01", "待报送", "-"),
                new ReportDtos.RegulatoryReportRow("RPT-SUS-202601", "SUSPICIOUS_TRANSACTION", "2026-01", "已报送", "2026-01-18 16:05")
        );
        return new ReportDtos.RegulatoryReportResponse("监管报表", LocalDateTime.now().toString(), reports);
    }

    @Override
    public ReportDtos.OperationReportResponse buildOperation() {
        ReportDtos.OperationSummary summary = new ReportDtos.OperationSummary(
                125680L,
                new BigDecimal("568234100.00"),
                new BigDecimal("12.5"),
                new BigDecimal("8562300.00")
        );
        List<ReportDtos.OperationDetailRow> details = List.of(
                new ReportDtos.OperationDetailRow("2026-01-15", 1256L, 45678L, new BigDecimal("89562300.00"), new BigDecimal("1234500.00")),
                new ReportDtos.OperationDetailRow("2026-01-14", 1180L, 44102L, new BigDecimal("87230120.00"), new BigDecimal("1199800.00")),
                new ReportDtos.OperationDetailRow("2026-01-13", 1095L, 42890L, new BigDecimal("85120000.00"), new BigDecimal("1156000.00"))
        );
        return new ReportDtos.OperationReportResponse("经营报表", LocalDateTime.now().toString(), summary, details);
    }
}
