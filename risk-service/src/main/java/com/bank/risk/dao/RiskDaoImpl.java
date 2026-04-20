package com.bank.risk.dao;

import com.bank.risk.api.RiskDtos;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RiskDaoImpl extends RiskDao {
    private final Set<Long> blacklist = ConcurrentHashMap.newKeySet();
    private final List<RiskDtos.RuleItem> rules = new ArrayList<>();

    public RiskDaoImpl() {
        rules.add(new RiskDtos.RuleItem("R1", "单笔金额上限", "交易", "50,000 元", true));
        rules.add(new RiskDtos.RuleItem("R2", "短时失败次数", "账户", "5 分钟内 3 次", true));
        rules.add(new RiskDtos.RuleItem("R3", "夜间大额", "交易", "22:00-06:00 且 >1 万", true));
        rules.add(new RiskDtos.RuleItem("R4", "黑名单命中", "名单", "直接拦截", true));
    }

    @Override
    public List<RiskDtos.RuleItem> getRules() {
        return List.copyOf(rules);
    }

    @Override
    public synchronized void setRuleEnabled(String ruleId, boolean enabled) {
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).id().equals(ruleId)) {
                RiskDtos.RuleItem old = rules.get(i);
                rules.set(i, new RiskDtos.RuleItem(old.id(), old.name(), old.category(), old.threshold(), enabled));
                return;
            }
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
