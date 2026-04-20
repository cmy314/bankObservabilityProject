package com.bank.merchant.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MerchantService {
    
    public Map<String, Object> onboard(String name, String type, String contact, String phone) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("merchantId", "M" + System.currentTimeMillis());
        result.put("message", "商户入驻申请已提交");
        return result;
    }
    
    public Map<String, Object> getRates(Long merchantId) {
        List<Map<String, Object>> rates = Arrays.asList(
            Map.of("merchantId", merchantId, "transactionType", "QR_CODE", "rateType", "PERCENTAGE", "rateValue", new BigDecimal("0.6")),
            Map.of("merchantId", merchantId, "transactionType", "CARD", "rateType", "PERCENTAGE", "rateValue", new BigDecimal("0.78"))
        );
        return Map.of("rates", rates);
    }
    
    public Map<String, Object> getSettlement(Long merchantId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingAmount", new BigDecimal("568920"));
        stats.put("settledAmount", new BigDecimal("2856320"));
        stats.put("frozenAmount", new BigDecimal("125680"));
        stats.put("settlementCount", 156);
        
        List<Map<String, Object>> records = Arrays.asList(
            Map.of("id", "ST202401001", "merchantId", merchantId, "amount", new BigDecimal("56890"),
                   "fee", new BigDecimal("341"), "status", "处理中", "createTime", LocalDateTime.now().toString()),
            Map.of("id", "ST202401002", "merchantId", merchantId, "amount", new BigDecimal("125680"),
                   "fee", new BigDecimal("754"), "status", "已结算", "createTime", LocalDateTime.now().minusDays(1).toString())
        );
        
        Map<String, Object> result = new HashMap<>(stats);
        result.put("records", records);
        return result;
    }
}
