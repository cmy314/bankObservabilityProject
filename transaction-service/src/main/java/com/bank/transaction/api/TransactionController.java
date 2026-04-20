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

    @PostMapping("/refund")
    public ResponseEntity<TransactionDtos.TxnResponse> refund(@Valid @RequestBody TransactionDtos.RefundRequest request) {
        return ResponseEntity.ok(transactionService.refund(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<TransactionDtos.TxnResponse> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new TransactionDtos.TxnResponse(ex.getMessage(), null));
    }
}
