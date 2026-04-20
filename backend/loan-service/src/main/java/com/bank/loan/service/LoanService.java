package com.bank.loan.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class LoanService {
    
    public Map<String, Object> getCreditLimit(Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("creditLimit", new BigDecimal("50000.00"));
        result.put("usedLimit", new BigDecimal("10000.00"));
        result.put("availableLimit", new BigDecimal("40000.00"));
        result.put("creditLevel", "AA");
        return result;
    }
    
    public Map<String, Object> applyLoan(Long userId, BigDecimal amount, Integer term, String purpose) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("loanId", "LN" + System.currentTimeMillis());
        result.put("approvedAmount", amount);
        result.put("interestRate", new BigDecimal("5.5"));
        result.put("status", "APPROVED");
        result.put("message", "贷款申请已批准");
        return result;
    }
    
    public Map<String, Object> getRepaymentPlan(Long userId, Long loanId) {
        List<Map<String, Object>> plans = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Map<String, Object> plan = new HashMap<>();
            plan.put("period", i);
            plan.put("dueDate", "2024-" + String.format("%02d", i) + "-15");
            plan.put("principal", new BigDecimal("833.33"));
            plan.put("interest", new BigDecimal("45.83"));
            plan.put("amount", new BigDecimal("879.16"));
            plan.put("status", i <= 3 ? "PAID" : "PENDING");
            plans.add(plan);
        }
        return Map.of("plans", plans);
    }
}
