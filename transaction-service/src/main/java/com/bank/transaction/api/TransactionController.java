package com.bank.transaction.api;

import com.bank.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionDtos.TxnResponse> transfer(@Valid @RequestBody TransactionDtos.TransferRequest request) {
        return ResponseEntity.ok(transactionService.transfer(request));
    }

    @PostMapping("/pay")
    public ResponseEntity<TransactionDtos.TxnResponse> pay(@Valid @RequestBody TransactionDtos.PayRequest request) {
        return ResponseEntity.ok(transactionService.pay(request));
    }

    @PostMapping("/recharge")
    public ResponseEntity<TransactionDtos.TxnResponse> recharge(@Valid @RequestBody TransactionDtos.RechargeRequest request) {
        return ResponseEntity.ok(transactionService.recharge(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<TransactionDtos.TxnResponse> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new TransactionDtos.TxnResponse(ex.getMessage(), null));
    }
}
