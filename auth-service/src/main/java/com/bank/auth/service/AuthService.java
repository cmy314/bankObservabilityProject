package com.bank.auth.service;

import com.bank.auth.api.AuthDtos;

public abstract class AuthService {
    public abstract AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request);

    public abstract AuthDtos.AuthResponse login(AuthDtos.LoginRequest request);

    public abstract AuthDtos.OpenAccountResponse openAccount(AuthDtos.OpenAccountRequest request);
}
