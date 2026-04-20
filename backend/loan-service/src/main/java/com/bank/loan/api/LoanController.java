package com.bank.loan.api;

import com.bank.loan.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/creditLimit")
    public ResponseEntity<?> getCreditLimit(@RequestBody Map<String, Long> request) {
        return ResponseEntity.ok(loanService.getCreditLimit(request.get("userId")));
    }

    @PostMapping("/borrow")
    public ResponseEntity<?> applyLoan(@RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        Integer term = Integer.valueOf(request.get("term").toString());
        String purpose = request.get("purpose").toString();
        return ResponseEntity.ok(loanService.applyLoan(userId, amount, term, purpose));
    }

    @PostMapping("/repaymentPlan")
    public ResponseEntity<?> getRepaymentPlan(@RequestBody Map<String, Long> request) {
        return ResponseEntity.ok(loanService.getRepaymentPlan(request.get("userId"), request.get("loanId")));
    }
}
