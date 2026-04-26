package com.bank.risk.service;

import com.bank.risk.api.RiskDtos;
import com.bank.risk.dao.RiskDao;
import com.bank.risk.security.CardUserAuth;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RiskServiceImpl extends RiskService {
    private static final BigDecimal LARGE_AMOUNT = new BigDecimal("50000");

    private final RiskDao riskDao;
    private final CardUserAuth cardUserAuth;

    public RiskServiceImpl(RiskDao riskDao, CardUserAuth cardUserAuth) {
        this.riskDao = riskDao;
        this.cardUserAuth = cardUserAuth;
    }

    @Override
    public RiskDtos.RuleListResponse ruleList() {
        return new RiskDtos.RuleListResponse(riskDao.getRules());
    }

    @Override
    public RiskDtos.ToggleRuleResponse toggleRule(RiskDtos.ToggleRuleRequest request) {
        riskDao.setRuleEnabled(request.ruleId(), request.enabled());
        return new RiskDtos.ToggleRuleResponse(riskDao.getRules(), "规则状态已更新");
    }

    @Override
    public RiskDtos.InterceptResponse intercept(RiskDtos.InterceptRequest request) {
        long userId = cardUserAuth.verifyAndResolveUserId(request.cardNo(), request.pin());
        if (request.amount() == null) {
            throw new IllegalArgumentException("amount 不能为空");
        }
        int score = 12;
        if (riskDao.getBlacklist().contains(userId)) {
            return new RiskDtos.InterceptResponse(true, false, "命中黑名单，交易拦截", "HIGH", 96);
        }
        if (request.amount().compareTo(LARGE_AMOUNT) > 0) {
            score = 78;
            return new RiskDtos.InterceptResponse(true, false, "交易金额过大，需人工审核", "MEDIUM", score);
        }
        if (request.amount().compareTo(new BigDecimal("20000")) > 0) {
            score = 42;
        }
        return new RiskDtos.InterceptResponse(false, true, "风控通过", "LOW", score);
    }

    @Override
    public RiskDtos.BlacklistResponse blacklist(RiskDtos.BlacklistRequest request) {
        String action = request.action().toUpperCase();
        if ("LIST".equals(action)) {
            List<Long> ids = riskDao.getBlacklist().stream().toList();
            return new RiskDtos.BlacklistResponse(ids, "当前黑名单用户");
        }
        long userId = cardUserAuth.verifyAndResolveUserId(request.cardNo(), request.pin());
        if ("ADD".equals(action)) {
            return new RiskDtos.BlacklistResponse(riskDao.addBlacklist(userId).stream().toList(), "加入黑名单成功");
        }
        if ("REMOVE".equals(action)) {
            return new RiskDtos.BlacklistResponse(riskDao.removeBlacklist(userId).stream().toList(), "移出黑名单成功");
        }
        throw new IllegalArgumentException("action 仅支持 LIST、ADD 或 REMOVE");
    }
}
