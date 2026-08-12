package com.bank.dbadmin.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public class DbAdminDtos {
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    public record LoginResponse(String token, long expiresInSeconds, String message) {}

    public record TablesResponse(List<String> tables) {}

    public record PageRequest(@NotBlank String table, Integer page, Integer size) {}

    public record InsertRequest(@NotBlank String table, @NotNull Map<String, Object> row) {}

    public record UpdateRequest(@NotBlank String table, long id, @NotNull Map<String, Object> row) {}

    public record DeleteRequest(@NotBlank String table, long id) {}

    public record ColumnsRequest(@NotBlank String table) {}

    public record ColumnInfo(String name, String dataType, boolean primaryKey, boolean autoIncrement) {}

    public record ColumnsResponse(List<ColumnInfo> columns) {}
}
