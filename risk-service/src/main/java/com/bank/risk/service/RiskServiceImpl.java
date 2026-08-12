package com.bank.risk.service;

import com.bank.risk.api.RiskDtos;
import com.bank.risk.dao.RiskDao;
import com.bank.risk.domain.AccountEntity;
import com.bank.risk.repo.AccountRepository;
import com.bank.risk.security.CardUserAuth;
import com.bank.risk.security.RiskAdminGuard;
import com.bank.risk.workload.WorkloadInjector;
import com.bank.risk.workload.WorkloadProfile;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class RiskServiceImpl extends RiskService {

    private final RiskDao riskDao;
    private final CardUserAuth cardUserAuth;
    private final RiskAdminGuard riskAdminGuard;
    private final AccountRepository accountRepository;
    private final JdbcTemplate jdbcTemplate;
    private final WorkloadInjector workloadInjector;

    public RiskServiceImpl(
            RiskDao riskDao,
            CardUserAuth cardUserAuth,
            RiskAdminGuard riskAdminGuard,
            AccountRepository accountRepository,
            JdbcTemplate jdbcTemplate,
            WorkloadInjector workloadInjector) {
        this.riskDao = riskDao;
        this.cardUserAuth = cardUserAuth;
        this.riskAdminGuard = riskAdminGuard;
        this.accountRepository = accountRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.workloadInjector = workloadInjector;
    }

    @Override
    public RiskDtos.RuleListResponse ruleList(RiskDtos.RuleListRequest request) {
        workloadInjector.apply(WorkloadProfile.RISK_ADMIN_READ);
        riskAdminGuard.assertAdmin(request.operatorPhone());
        return new RiskDtos.RuleListResponse(riskDao.getRules());
    }

    @Override
    public RiskDtos.ToggleRuleResponse toggleRule(RiskDtos.ToggleRuleRequest request) {
        workloadInjector.apply(WorkloadProfile.RISK_ADMIN_WRITE);
        riskAdminGuard.assertAdmin(request.operatorPhone());
        riskDao.setRuleEnabled(request.ruleId(), request.enabled());
        return new RiskDtos.ToggleRuleResponse(riskDao.getRules(), "规则状态已更新");
    }

    @Override
    public RiskDtos.UpdateRuleThresholdResponse updateRuleThreshold(RiskDtos.UpdateRuleThresholdRequest request) {
        workloadInjector.apply(WorkloadProfile.RISK_ADMIN_WRITE);
        riskAdminGuard.assertAdmin(request.operatorPhone());
        BigDecimal amount;
        try {
            amount = new BigDecimal(request.amount().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("amount 必须为合法数字");
        }
        riskDao.updateRuleAmount(request.ruleId(), amount);
        return new RiskDtos.UpdateRuleThresholdResponse(riskDao.getRules(), "规则校验数值已更新");
    }

    @Override
    public RiskDtos.InterceptResponse intercept(RiskDtos.InterceptRequest request) {
        workloadInjector.apply(WorkloadProfile.RISK_INTERCEPT);
        long userId = cardUserAuth.verifyAndResolveUserId(request.cardNo(), request.pin());
        if (request.amount() == null) {
            throw new IllegalArgumentException("amount 不能为空");
        }
        int score = 12;
        if (riskDao.isRuleEnabled("R4") && riskDao.getBlacklist().contains(userId)) {
            return new RiskDtos.InterceptResponse(true, false, "命中黑名单，交易拦截", "HIGH", 96);
        }
        BigDecimal singleMax = riskDao.getSingleTxnMax();
        if (riskDao.isRuleEnabled("R1") && request.amount().compareTo(singleMax) > 0) {
            return new RiskDtos.InterceptResponse(true, false, "交易金额超过单笔上限，需人工审核", "MEDIUM", 78);
        }
        if (riskDao.isRuleEnabled("R3") && request.amount().compareTo(riskDao.getElevatedAmountThreshold()) > 0) {
            score = 42;
        }
        return new RiskDtos.InterceptResponse(false, true, "风控通过", "LOW", score);
    }

    @Override
    public RiskDtos.BlacklistResponse blacklist(RiskDtos.BlacklistRequest request) {
        workloadInjector.apply(WorkloadProfile.RISK_ADMIN_WRITE);
        riskAdminGuard.assertAdmin(request.operatorPhone());
        String action = request.action().trim().toUpperCase();
        if ("LIST".equals(action)) {
            List<RiskDtos.BlacklistUserRow> rows = listBlacklistRows();
            return new RiskDtos.BlacklistResponse(rows, "当前黑名单用户");
        }
        if (request.cardNo() == null || request.cardNo().isBlank()
                || request.idNumber() == null || request.idNumber().isBlank()) {
            throw new IllegalArgumentException("加入/移出黑名单需提供卡号与证件号");
        }
        long userId = resolveUserIdByCardAndIdNumber(request.cardNo(), request.idNumber());
        if ("ADD".equals(action)) {
            riskDao.addBlacklist(userId);
            return new RiskDtos.BlacklistResponse(listBlacklistRows(), "加入黑名单成功");
        }
        if ("REMOVE".equals(action)) {
            riskDao.removeBlacklist(userId);
            return new RiskDtos.BlacklistResponse(listBlacklistRows(), "移出黑名单成功");
        }
        throw new IllegalArgumentException("action 仅支持 LIST、ADD 或 REMOVE");
    }

    private List<RiskDtos.BlacklistUserRow> listBlacklistRows() {
        List<Long> ids = riskDao.getBlacklist().stream().sorted().toList();
        List<RiskDtos.BlacklistUserRow> rows = new ArrayList<>();
        for (Long uid : ids) {
            try {
                String idNumber = jdbcTemplate.queryForObject(
                        "SELECT id_number FROM users WHERE id = ? LIMIT 1",
                        String.class,
                        uid);
                rows.add(new RiskDtos.BlacklistUserRow(uid, idNumber != null ? idNumber : "—"));
            } catch (EmptyResultDataAccessException e) {
                rows.add(new RiskDtos.BlacklistUserRow(uid, "—"));
            }
        }
        return rows;
    }

    private long resolveUserIdByCardAndIdNumber(String cardNo, String idNumber) {
        String normalized = normalizeCardNo(cardNo);
        AccountEntity acc = accountRepository
                .findByCardNo(normalized)
                .orElseThrow(() -> new IllegalArgumentException("卡号不存在"));
        String idn = idNumber.trim();
        if (!acc.getIdNumber().equals(idn)) {
            throw new IllegalArgumentException("卡号与证件号不匹配");
        }
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE user_id = ? LIMIT 1",
                    Long.class,
                    acc.getBizUserId());
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("未找到业务用户");
        }
    }

    private static String normalizeCardNo(String cardNo) {
        if (cardNo == null) {
            return "";
        }
        String s = cardNo.replace(" ", "");
        if (!s.matches("\\d+")) {
            throw new IllegalArgumentException("卡号只能包含数字");
        }
        return s;
    }
}
