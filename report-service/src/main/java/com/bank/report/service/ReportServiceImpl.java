package com.bank.report.service;

import com.bank.report.api.ReportDtos;
import com.bank.report.dao.ReportDao;
import com.bank.report.workload.WorkloadInjector;
import com.bank.report.workload.WorkloadProfile;
import org.springframework.stereotype.Service;

@Service
public class ReportServiceImpl extends ReportService {
    private final ReportDao reportDao;
    private final WorkloadInjector workloadInjector;

    public ReportServiceImpl(ReportDao reportDao, WorkloadInjector workloadInjector) {
        this.reportDao = reportDao;
        this.workloadInjector = workloadInjector;
    }

    @Override
    public ReportDtos.EodReportResponse eod(ReportDtos.EodRequest request) {
        workloadInjector.apply(WorkloadProfile.RPT_EOD);
        return reportDao.buildEod(request.date());
    }

    @Override
    public ReportDtos.RegulatoryReportResponse regulatory() {
        workloadInjector.apply(WorkloadProfile.RPT_REGULATORY);
        return reportDao.buildRegulatory();
    }

    @Override
    public ReportDtos.OperationReportResponse operation() {
        workloadInjector.apply(WorkloadProfile.RPT_OPERATION);
        return reportDao.buildOperation();
    }
}
