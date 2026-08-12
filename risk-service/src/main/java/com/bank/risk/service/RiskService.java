package com.bank.risk.service;

import com.bank.risk.api.RiskDtos;

public abstract class RiskService {
    public abstract RiskDtos.RuleListResponse ruleList(RiskDtos.RuleListRequest request);

    public abstract RiskDtos.ToggleRuleResponse toggleRule(RiskDtos.ToggleRuleRequest request);

    public abstract RiskDtos.UpdateRuleThresholdResponse updateRuleThreshold(RiskDtos.UpdateRuleThresholdRequest request);

    public abstract RiskDtos.InterceptResponse intercept(RiskDtos.InterceptRequest request);

    public abstract RiskDtos.BlacklistResponse blacklist(RiskDtos.BlacklistRequest request);
}
