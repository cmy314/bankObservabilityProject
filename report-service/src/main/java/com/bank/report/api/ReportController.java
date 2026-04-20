package com.bank.report.api;

import com.bank.report.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/eodReconcile")
    public ResponseEntity<ReportDtos.EodReportResponse> eodReconcile(@Valid @RequestBody ReportDtos.EodRequest request) {
        return ResponseEntity.ok(reportService.eod(request));
    }

    @PostMapping("/regulatoryReport")
    public ResponseEntity<ReportDtos.RegulatoryReportResponse> regulatoryReport() {
        return ResponseEntity.ok(reportService.regulatory());
    }

    @PostMapping("/operationReport")
    public ResponseEntity<ReportDtos.OperationReportResponse> operationReport() {
        return ResponseEntity.ok(reportService.operation());
    }
}
