package com.bank.risk.dao;

import com.bank.risk.api.RiskDtos;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RiskDaoImpl extends RiskDao {
    private final Set<Long> blacklist = ConcurrentHashMap.newKeySet();
    private final List<RiskDtos.RuleItem> rules = new ArrayList<>();

    private BigDecimal r1SingleTxnMax = new BigDecimal("50000");
    private BigDecimal r3ElevatedMin = new BigDecimal("20000");

    public RiskDaoImpl() {
        rebuildRulesFromAmounts();
    }

    private void rebuildRulesFromAmounts() {
        rules.clear();
        rules.add(new RiskDtos.RuleItem(
                "R1",
                "单笔金额上限",
                "交易",
                r1SingleTxnMax.toPlainString() + " 元（超过即拦截）",
                true));
        rules.add(new RiskDtos.RuleItem("R2", "短时失败次数", "账户", "5 分钟内 3 次", true));
        rules.add(new RiskDtos.RuleItem(
                "R3",
                "夜间大额",
                "交易",
                "22:00-06:00 场景下 >" + r3ElevatedMin.toPlainString() + " 元提高风控评分",
                true));
        rules.add(new RiskDtos.RuleItem("R4", "黑名单命中", "名单", "直接拦截", true));
    }

    private void patchRuleDisplay(String ruleId) {
        if ("R1".equals(ruleId)) {
            replaceRule("R1", r1SingleTxnMax.toPlainString() + " 元（超过即拦截）");
        } else if ("R3".equals(ruleId)) {
            replaceRule("R3", "22:00-06:00 场景下 >" + r3ElevatedMin.toPlainString() + " 元提高风控评分");
        }
    }

    private void replaceRule(String ruleId, String newThreshold) {
        for (int i = 0; i < rules.size(); i++) {
            RiskDtos.RuleItem old = rules.get(i);
            if (old.id().equals(ruleId)) {
                rules.set(i, new RiskDtos.RuleItem(old.id(), old.name(), old.category(), newThreshold, old.enabled()));
                return;
            }
        }
    }

    @Override
    public List<RiskDtos.RuleItem> getRules() {
        return List.copyOf(rules);
    }

    @Override
    public synchronized void setRuleEnabled(String ruleId, boolean enabled) {
        for (int i = 0; i < rules.size(); i++) {
            RiskDtos.RuleItem old = rules.get(i);
            if (old.id().equals(ruleId)) {
                rules.set(i, new RiskDtos.RuleItem(old.id(), old.name(), old.category(), old.threshold(), enabled));
                return;
            }
        }
    }

    @Override
    public boolean isRuleEnabled(String ruleId) {
        for (RiskDtos.RuleItem r : rules) {
            if (r.id().equals(ruleId)) {
                return r.enabled();
            }
        }
        return false;
    }

    @Override
    public BigDecimal getSingleTxnMax() {
        return r1SingleTxnMax;
    }

    @Override
    public BigDecimal getElevatedAmountThreshold() {
        return r3ElevatedMin;
    }

    @Override
    public synchronized void updateRuleAmount(String ruleId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
        if ("R1".equals(ruleId)) {
            r1SingleTxnMax = amount;
            patchRuleDisplay("R1");
        } else if ("R3".equals(ruleId)) {
            r3ElevatedMin = amount;
            patchRuleDisplay("R3");
        } else {
            throw new IllegalArgumentException("仅支持更新规则 R1 或 R3 的校验金额");
        }
    }

    @Override
    public Set<Long> getBlacklist() {
        return new LinkedHashSet<>(blacklist);
    }

    @Override
    public Set<Long> addBlacklist(Long userId) {
        blacklist.add(userId);
        return getBlacklist();
    }

    @Override
    public Set<Long> removeBlacklist(Long userId) {
        blacklist.remove(userId);
        return getBlacklist();
    }
}
