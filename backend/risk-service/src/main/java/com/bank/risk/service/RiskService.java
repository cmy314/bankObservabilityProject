package com.bank.risk.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class RiskService {
    
    private static final BigDecimal AMOUNT_THRESHOLD = new BigDecimal("50000");
    private static final BigDecimal HIGH_RISK_SCORE = new BigDecimal("70");
    private static final BigDecimal MEDIUM_RISK_SCORE = new BigDecimal("40");
    
    public Map<String, Object> checkTransaction(Long userId, BigDecimal amount, String transactionType, String location) {
        Map<String, Object> result = new HashMap<>();
        Random random = new Random();
        BigDecimal riskScore = new BigDecimal(random.nextInt(100));
        
        List<Map<String, String>> riskFactors = new ArrayList<>();
        
        if (amount.compareTo(AMOUNT_THRESHOLD) > 0) {
            Map<String, String> factor = new HashMap<>();
            factor.put("factor", "大额交易");
            factor.put("level", "MEDIUM");
            riskFactors.add(factor);
        }
        
        if ("WITHDRAW".equals(transactionType)) {
            Map<String, String> factor = new HashMap<>();
            factor.put("factor", "提现交易");
            factor.put("level", "HIGH");
            riskFactors.add(factor);
        }
        
        result.put("riskScore", riskScore);
        result.put("riskLevel", riskScore.compareTo(HIGH_RISK_SCORE) > 0 ? "HIGH" : 
                              riskScore.compareTo(MEDIUM_RISK_SCORE) > 0 ? "MEDIUM" : "LOW");
        result.put("riskFactors", riskFactors);
        result.put("allowed", riskScore.compareTo(HIGH_RISK_SCORE) < 0);
        return result;
    }
    
    public Map<String, Object> getRules() {
        List<Map<String, Object>> rules = Arrays.asList(
            Map.of("id", 1, "name", "单笔金额上限", "threshold", 50000, "enabled", true),
            Map.of("id", 2, "name", "日交易次数限制", "threshold", 100, "enabled", true),
            Map.of("id", 3, "name", "夜间交易限制", "threshold", 22, "enabled", false)
        );
        return Map.of("rules", rules);
    }
    
    public Map<String, Object> getBlacklist() {
        List<Map<String, Object>> blacklist = Arrays.asList(
            Map.of("id", 1, "targetId", "user_1001", "type", "USER", "reason", "涉嫌欺诈"),
            Map.of("id", 2, "targetId", "merchant_888", "type", "MERCHANT", "reason", "违规经营")
        );
        return Map.of("blacklist", blacklist);
    }
}
