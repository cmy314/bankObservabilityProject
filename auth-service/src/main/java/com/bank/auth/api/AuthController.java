package com.bank.auth.api;

import com.bank.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/openAccount")
    public ResponseEntity<AuthDtos.OpenAccountResponse> openAccount(@Valid @RequestBody AuthDtos.OpenAccountRequest request) {
        try {
            return ResponseEntity.ok(authService.openAccount(request));
        } catch (IllegalStateException ex) {
            return ResponseEntity.internalServerError()
                    .body(new AuthDtos.OpenAccountResponse(null, "FAILED", ex.getMessage()));
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<AuthDtos.AuthResponse> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new AuthDtos.AuthResponse(null, null, null, ex.getMessage(), null, false));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<AuthDtos.AuthResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        return ResponseEntity.badRequest()
                .body(new AuthDtos.AuthResponse(
                        null,
                        null,
                        null,
                        "数据冲突：该手机号、证件号或卡号可能已被占用，请更换后重试",
                        null,
                        false));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AuthDtos.AuthResponse> handleValid(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "注册参数不合法，请检查必填项与日期格式"
                : ex.getBindingResult().getFieldErrors().get(0).getField()
                        + " " + ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().body(new AuthDtos.AuthResponse(null, null, null, msg, null, false));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AuthDtos.AuthResponse> handleBadJson(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new AuthDtos.AuthResponse(
                        null,
                        null,
                        null,
                        "请求体格式错误，请检查证件有效期是否为合法日期 (YYYY-MM-DD)",
                        null,
                        false));
    }
}
