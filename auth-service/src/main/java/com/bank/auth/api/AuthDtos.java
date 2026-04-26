package com.bank.auth.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class AuthDtos {
    public record RegisterRequest(
            @NotBlank String bizUserId,
            @NotBlank String fullName,
            @NotBlank String idNumber,
            @NotBlank String idType,
            @NotBlank String phone,
            @NotBlank String address,
            @NotBlank String nationality,
            @NotBlank String gender,
            @NotNull LocalDate idExpiry,
            @NotBlank String password,
            @NotBlank String cardNo,
            @NotBlank String cardPin,
            @NotBlank String occupation
    ) {
    }

    public record LoginRequest(@NotBlank String phone, @NotBlank String password) {
    }

    public record AuthResponse(Long userId, String username, String token, String message) {
    }
}
