package com.bank.risk.dao;

import com.bank.risk.api.RiskDtos;

import java.util.List;
import java.util.Set;

public abstract class RiskDao {
    public abstract List<RiskDtos.RuleItem> getRules();

    public abstract void setRuleEnabled(String ruleId, boolean enabled);

    public abstract Set<Long> getBlacklist();

    public abstract Set<Long> addBlacklist(Long userId);

    public abstract Set<Long> removeBlacklist(Long userId);
}
