package com.bank.transaction.api;

import com.bank.transaction.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> request) {
        Long fromUserId = Long.valueOf(request.get("fromUserId").toString());
        Long toUserId = Long.valueOf(request.get("toUserId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String remark = request.get("remark") != null ? request.get("remark").toString() : "";
        return ResponseEntity.ok(transactionService.transfer(fromUserId, toUserId, amount, remark));
    }

    @PostMapping("/pay")
    public ResponseEntity<?> pay(@RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        Long merchantId = Long.valueOf(request.get("merchantId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        return ResponseEntity.ok(transactionService.pay(userId, merchantId, amount));
    }

    @PostMapping("/refund")
    public ResponseEntity<?> refund(@RequestBody Map<String, Object> request) {
        String orderNo = request.get("orderNo").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        return ResponseEntity.ok(transactionService.refund(orderNo, amount));
    }
}
