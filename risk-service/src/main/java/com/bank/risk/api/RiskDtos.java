package com.bank.risk.api;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;

public class RiskDtos {
    public record RuleItem(String id, String name, String category, String threshold, boolean enabled) {}

    public record RuleListRequest(@NotBlank String operatorPhone) {}

    public record RuleListResponse(List<RuleItem> rules) {}

    public record ToggleRuleRequest(@NotBlank String operatorPhone, @NotBlank String ruleId, boolean enabled) {}

    public record ToggleRuleResponse(List<RuleItem> rules, String message) {}

    public record UpdateRuleThresholdRequest(
            @NotBlank String operatorPhone,
            @NotBlank String ruleId,
            @NotBlank String amount
    ) {}

    public record UpdateRuleThresholdResponse(List<RuleItem> rules, String message) {}

    public record InterceptRequest(@NotBlank String cardNo, @NotBlank String pin, @NotBlank String scene, BigDecimal amount) {}

    public record InterceptResponse(
            boolean blocked,
            boolean allowed,
            String reason,
            String riskLevel,
            int riskScore
    ) {}

    /**
     * LIST：仅需 operatorPhone；ADD/REMOVE：卡号 + 证件号（校验为同一客户）。
     */
    public record BlacklistRequest(
            @NotBlank String action,
            @NotBlank String operatorPhone,
            String cardNo,
            String idNumber
    ) {}

    public record BlacklistUserRow(Long userId, String idNumber) {}

    public record BlacklistResponse(List<BlacklistUserRow> users, String message) {}
}
