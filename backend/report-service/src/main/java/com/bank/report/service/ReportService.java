package com.bank.report.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {
    
    public Map<String, Object> getEodReport(String date) {
        List<Map<String, Object>> records = Arrays.asList(
            Map.of("date", date, "channel", "支付宝", "totalCount", 5621, 
                   "totalAmount", new BigDecimal("8956230"), "successCount", 5618, "failCount", 3, "status", "SUCCESS"),
            Map.of("date", date, "channel", "微信支付", "totalCount", 4892,
                   "totalAmount", new BigDecimal("7654320"), "successCount", 4889, "failCount", 3, "status", "SUCCESS"),
            Map.of("date", date, "channel", "银联", "totalCount", 3821,
                   "totalAmount", new BigDecimal("9823450"), "successCount", 3818, "failCount", 3, "status", "PENDING")
        );
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTransactions", 15842);
        stats.put("totalAmount", new BigDecimal("28563420"));
        stats.put("exceptionCount", 23);
        stats.put("status", "已完成");
        
        Map<String, Object> result = new HashMap<>(stats);
        result.put("records", records);
        return result;
    }
    
    public Map<String, Object> getOperationReport() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("activeUsers", 125680);
        stats.put("transactionAmount", new BigDecimal("568234100"));
        stats.put("growthRate", 12.5);
        stats.put("revenue", new BigDecimal("8562300"));
        
        List<Map<String, Object>> details = Arrays.asList(
            Map.of("date", LocalDate.now().toString(), "newUsers", 1256, "transactions", 45678,
                   "amount", new BigDecimal("89562300"), "revenue", new BigDecimal("1234500")),
            Map.of("date", LocalDate.now().minusDays(1).toString(), "newUsers", 1189, "transactions", 42156,
                   "amount", new BigDecimal("82345600"), "revenue", new BigDecimal("1156800"))
        );
        
        Map<String, Object> result = new HashMap<>(stats);
        result.put("details", details);
        return result;
    }
    
    public Map<String, Object> getRegulatoryReports() {
        List<Map<String, Object>> reports = Arrays.asList(
            Map.of("id", "RPT202401001", "type", "LARGE_TRANSACTION", "period", "2024-01", 
                   "status", "已报送", "submitTime", "2024-01-15 10:30"),
            Map.of("id", "RPT202401002", "type", "SUSPICIOUS_TRANSACTION", "period", "2024-01",
                   "status", "待报送", "submitTime", "-")
        );
        return Map.of("reports", reports);
    }
}
