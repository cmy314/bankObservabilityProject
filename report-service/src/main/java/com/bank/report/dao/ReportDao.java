package com.bank.report.dao;

import com.bank.report.api.ReportDtos;

import java.util.List;

public abstract class ReportDao {
    public abstract ReportDtos.EodReportResponse buildEod(String date);

    public abstract ReportDtos.RegulatoryReportResponse buildRegulatory();

    public abstract ReportDtos.OperationReportResponse buildOperation();
}
