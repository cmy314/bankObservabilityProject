package com.bank.loan.api;

import com.bank.loan.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/creditLimit")
    public ResponseEntity<LoanDtos.CreditLimitResponse> creditLimit(@Valid @RequestBody LoanDtos.CreditLimitRequest request) {
        return ResponseEntity.ok(loanService.creditLimit(request));
    }

    @PostMapping("/borrow")
    public ResponseEntity<LoanDtos.BorrowResponse> borrow(@Valid @RequestBody LoanDtos.BorrowRequest request) {
        return ResponseEntity.ok(loanService.borrow(request));
    }

    @PostMapping("/repaymentPlan")
    public ResponseEntity<LoanDtos.RepaymentPlanResponse> repaymentPlan(@Valid @RequestBody LoanDtos.RepaymentPlanRequest request) {
        return ResponseEntity.ok(loanService.repaymentPlan(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
