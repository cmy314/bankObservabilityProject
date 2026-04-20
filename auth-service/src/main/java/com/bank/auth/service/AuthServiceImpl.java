package com.bank.auth.service;

import com.bank.auth.api.AuthDtos;
import com.bank.auth.dao.AuthUserDao;
import com.bank.auth.user.User;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl extends AuthService {
    private final AuthUserDao authUserDao;

    public AuthServiceImpl(AuthUserDao authUserDao) {
        this.authUserDao = authUserDao;
    }

    @Override
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        authUserDao.findByUsername(request.username()).ifPresent(u -> {
            throw new IllegalArgumentException("用户名已存在");
        });

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(request.password());
        user.setFullName(request.fullName() == null ? request.username() : request.fullName());
        User saved = authUserDao.save(user);
        return new AuthDtos.AuthResponse(saved.getId(), saved.getUsername(), "token-" + saved.getId(), "注册成功");
    }

    @Override
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        User user = authUserDao.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!user.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("密码错误");
        }
        return new AuthDtos.AuthResponse(user.getId(), user.getUsername(), "token-" + user.getId(), "登录成功");
    }
}
