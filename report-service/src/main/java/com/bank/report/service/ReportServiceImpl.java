package com.bank.report.service;

import com.bank.report.api.ReportDtos;
import com.bank.report.dao.ReportDao;
import org.springframework.stereotype.Service;

@Service
public class ReportServiceImpl extends ReportService {
    private final ReportDao reportDao;

    public ReportServiceImpl(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    @Override
    public ReportDtos.EodReportResponse eod(ReportDtos.EodRequest request) {
        return reportDao.buildEod(request.date());
    }

    @Override
    public ReportDtos.RegulatoryReportResponse regulatory() {
        return reportDao.buildRegulatory();
    }

    @Override
    public ReportDtos.OperationReportResponse operation() {
        return reportDao.buildOperation();
    }
}
