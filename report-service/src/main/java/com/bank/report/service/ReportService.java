package com.bank.report.service;

import com.bank.report.api.ReportDtos;

public abstract class ReportService {
    public abstract ReportDtos.EodReportResponse eod(ReportDtos.EodRequest request);

    public abstract ReportDtos.RegulatoryReportResponse regulatory();

    public abstract ReportDtos.OperationReportResponse operation();
}
