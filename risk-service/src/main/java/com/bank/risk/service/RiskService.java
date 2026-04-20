package com.bank.risk.service;

import com.bank.risk.api.RiskDtos;

public abstract class RiskService {
    public abstract RiskDtos.RuleListResponse ruleList();

    public abstract RiskDtos.ToggleRuleResponse toggleRule(RiskDtos.ToggleRuleRequest request);

    public abstract RiskDtos.InterceptResponse intercept(RiskDtos.InterceptRequest request);

    public abstract RiskDtos.BlacklistResponse blacklist(RiskDtos.BlacklistRequest request);
}
