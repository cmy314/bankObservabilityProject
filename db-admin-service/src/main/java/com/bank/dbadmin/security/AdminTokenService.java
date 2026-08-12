package com.bank.dbadmin.security;

import com.bank.dbadmin.config.DbAdminProperties;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AdminTokenService {
    private final DbAdminProperties props;
    private final Map<String, Long> tokenExpiry = new ConcurrentHashMap<>();

    public AdminTokenService(DbAdminProperties props) {
        this.props = props;
    }

    public String issueToken() {
        cleanup();
        String t = UUID.randomUUID().toString().replace("-", "");
        long exp = System.currentTimeMillis() + props.getTokenTtlSeconds() * 1000L;
        tokenExpiry.put(t, exp);
        return t;
    }

    public void validate(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("缺少令牌，请先登录");
        }
        Long exp = tokenExpiry.get(token.trim());
        if (exp == null || System.currentTimeMillis() > exp) {
            tokenExpiry.remove(token.trim());
            throw new IllegalArgumentException("令牌无效或已过期，请重新登录");
        }
    }

    public void invalidate(String token) {
        if (token != null) {
            tokenExpiry.remove(token.trim());
        }
    }

    private void cleanup() {
        long now = System.currentTimeMillis();
        tokenExpiry.entrySet().removeIf(e -> e.getValue() < now);
    }
}
