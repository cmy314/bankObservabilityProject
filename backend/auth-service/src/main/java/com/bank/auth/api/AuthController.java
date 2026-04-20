package com.bank.auth.api;

import com.bank.auth.entity.User;
import com.bank.auth.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        
        User user = authService.login(username, password);
        if (user != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            response.put("fullName", user.getFullName());
            response.put("message", "登录成功");
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名或密码错误"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String fullName = request.get("fullName");
        
        User user = authService.register(username, password, fullName);
        if (user != null) {
            return ResponseEntity.ok(Map.of("success", true, "userId", user.getId(), "message", "注册成功"));
        }
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名已存在"));
    }
}
