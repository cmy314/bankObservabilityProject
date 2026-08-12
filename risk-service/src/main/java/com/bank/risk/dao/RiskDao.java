package com.bank.risk.dao;

import com.bank.risk.api.RiskDtos;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public abstract class RiskDao {
    public abstract List<RiskDtos.RuleItem> getRules();

    public abstract void setRuleEnabled(String ruleId, boolean enabled);

    public abstract boolean isRuleEnabled(String ruleId);

    public abstract BigDecimal getSingleTxnMax();

    public abstract BigDecimal getElevatedAmountThreshold();

    /**
     * 更新规则校验金额：支持 R1（单笔拦截上限）、R3（大额关注阈值，与展示文案一致）。
     */
    public abstract void updateRuleAmount(String ruleId, BigDecimal amount);

    public abstract Set<Long> getBlacklist();

    public abstract Set<Long> addBlacklist(Long userId);

    public abstract Set<Long> removeBlacklist(Long userId);
}
