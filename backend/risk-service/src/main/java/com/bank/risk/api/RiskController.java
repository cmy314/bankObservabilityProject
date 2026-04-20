package com.bank.risk.api;

import com.bank.risk.service.RiskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/")
public class RiskController {
    private final RiskService riskService;

    public RiskController(RiskService riskService) {
        this.riskService = riskService;
    }

    @PostMapping("/intercept")
    public ResponseEntity<?> checkTransaction(@RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String transactionType = request.get("transactionType").toString();
        String location = request.get("location") != null ? request.get("location").toString() : "";
        return ResponseEntity.ok(riskService.checkTransaction(userId, amount, transactionType, location));
    }

    @GetMapping("/rules")
    public ResponseEntity<?> getRules() {
        return ResponseEntity.ok(riskService.getRules());
    }

    @GetMapping("/blacklist")
    public ResponseEntity<?> getBlacklist() {
        return ResponseEntity.ok(riskService.getBlacklist());
    }
}
