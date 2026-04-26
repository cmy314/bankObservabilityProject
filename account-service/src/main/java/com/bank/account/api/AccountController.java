package com.bank.account.api;

import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/queryBalance")
    public ResponseEntity<AccountDtos.BalanceResponse> queryBalance(@Valid @RequestBody AccountDtos.BalanceRequest request) {
        return ResponseEntity.ok(accountService.queryBalance(request));
    }

    @PostMapping("/queryHistory")
    public ResponseEntity<AccountDtos.HistoryResponse> queryHistory(@Valid @RequestBody AccountDtos.HistoryRequest request) {
        return ResponseEntity.ok(accountService.queryHistory(request));
    }

    @PostMapping("/profile")
    public ResponseEntity<AccountDtos.ProfileResponse> getProfile(@Valid @RequestBody AccountDtos.ProfileQueryRequest request) {
        return ResponseEntity.ok(accountService.getProfile(request));
    }

    @PostMapping("/cardsByUserId")
    public ResponseEntity<AccountDtos.IdNumberCardsResponse> cardsByUserId(@Valid @RequestBody AccountDtos.UserIdCardsRequest request) {
        return ResponseEntity.ok(accountService.listCardsByUserId(request));
    }

    @PostMapping("/updateProfile")
    public ResponseEntity<AccountDtos.CommonResponse> updateProfile(@Valid @RequestBody AccountDtos.UpdateProfileRequest request) {
        return ResponseEntity.ok(accountService.updateProfile(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<AccountDtos.CommonResponse> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new AccountDtos.CommonResponse(ex.getMessage()));
    }
}
