package com.bank.report.api;

import com.bank.report.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/eod")
    public ResponseEntity<?> getEodReport() {
        return ResponseEntity.ok(reportService.getEodReport(LocalDate.now().toString()));
    }

    @GetMapping("/operation")
    public ResponseEntity<?> getOperationReport() {
        return ResponseEntity.ok(reportService.getOperationReport());
    }

    @GetMapping("/regulatory")
    public ResponseEntity<?> getRegulatoryReports() {
        return ResponseEntity.ok(reportService.getRegulatoryReports());
    }
}
