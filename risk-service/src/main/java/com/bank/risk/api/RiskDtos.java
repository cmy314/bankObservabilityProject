package com.bank.risk.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class RiskDtos {
    public record RuleItem(String id, String name, String category, String threshold, boolean enabled) {}

    public record RuleListResponse(List<RuleItem> rules) {}

    public record ToggleRuleRequest(@NotBlank String ruleId, boolean enabled) {}

    public record ToggleRuleResponse(List<RuleItem> rules, String message) {}

    public record InterceptRequest(@NotNull Long userId, @NotBlank String scene, @NotNull BigDecimal amount) {}

    public record InterceptResponse(
            boolean blocked,
            boolean allowed,
            String reason,
            String riskLevel,
            int riskScore
    ) {}

    public record BlacklistRequest(@NotBlank String action, Long userId) {}

    public record BlacklistResponse(List<Long> userIds, String message) {}
}
