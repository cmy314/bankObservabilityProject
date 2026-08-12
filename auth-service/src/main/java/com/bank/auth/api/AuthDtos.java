package com.bank.auth.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class AuthDtos {
    public record RegisterRequest(
            @NotBlank String fullName,
            @NotBlank String idNumber,
            @NotBlank String idType,
            @NotBlank String phone,
            @NotBlank String address,
            @NotBlank String nationality,
            @NotBlank String gender,
            @NotNull LocalDate idExpiry,
            @NotBlank String password,
            @NotBlank String occupation
    ) {
    }

    public record LoginRequest(@NotBlank String phone, @NotBlank String password) {
    }

    public record OpenAccountRequest(
            @NotBlank String idNumber,
            @NotBlank String phone,
            @NotBlank String password,
            @NotBlank String confirmPassword
    ) {
    }

    /** status：SUCCESS / FAILED */
    public record OpenAccountResponse(String cardNo, String status, String message) {
    }

    /**
     * @param userId    内部主键 {@code users.id}，仅供服务端；前端请使用 {@code bizUserId}
     * @param bizUserId 业务客户号 {@code users.user_id}（10 位），前端会话与账户类接口请使用该字段
     */
    public record AuthResponse(Long userId, String username, String token, String message, String bizUserId, boolean admin) {
    }
}
