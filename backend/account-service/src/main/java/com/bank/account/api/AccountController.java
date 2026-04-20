package com.bank.account.api;

import com.bank.account.entity.TransactionRecord;
import com.bank.account.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/queryBalance")
    public ResponseEntity<?> queryBalance(@RequestBody Map<String, Long> request) {
        return ResponseEntity.ok(accountService.queryBalance(request.get("userId")));
    }

    @PostMapping("/queryHistory")
    public ResponseEntity<?> queryHistory(@RequestBody Map<String, Long> request) {
        List<TransactionRecord> history = accountService.queryHistory(request.get("userId"));
        return ResponseEntity.ok(Map.of("history", history));
    }

    @PostMapping("/updateBalance")
    public ResponseEntity<?> updateBalance(@RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String type = request.get("type").toString();
        String description = request.get("description").toString();
        return ResponseEntity.ok(accountService.updateBalance(userId, amount, type, description));
    }
}
