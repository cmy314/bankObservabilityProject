package com.bank.transaction.security;

import com.bank.transaction.domain.AccountEntity;
import com.bank.transaction.repo.AccountRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CardUserAuth {
    private final AccountRepository accountRepository;
    private final JdbcTemplate jdbcTemplate;

    public CardUserAuth(AccountRepository accountRepository, JdbcTemplate jdbcTemplate) {
        this.accountRepository = accountRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public AccountEntity verifyAndResolveAccount(String cardNo, String pin) {
        String normalized = normalizeCardNo(cardNo);
        Optional<AccountEntity> opt = accountRepository.findByCardNo(normalized);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException(
                    "本行未登记该银行卡号。他行预付卡仅用于「充值」页第一栏，不能用于查余额/流水/转账的付款卡");
        }
        AccountEntity a = opt.get();
        if (a.getCardPin() == null || !a.getCardPin().equals(pin)) {
            throw new IllegalArgumentException("卡密码错误");
        }
        return a;
    }

    public long verifyAndResolveUserId(String cardNo, String pin) {
        return resolveUserIdForAccount(verifyAndResolveAccount(cardNo, pin));
    }

    public long resolveUserIdForAccount(AccountEntity a) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE user_id = ? LIMIT 1",
                    Long.class,
                    a.getBizUserId());
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("未找到业务用户");
        }
    }

    public AccountEntity findAccountByCardNo(String cardNo) {
        String n = normalizeCardNo(cardNo);
        return accountRepository
                .findByCardNo(n)
                .orElseThrow(() -> new IllegalArgumentException("本行未登记该银行卡号"));
    }

    /**
     * 解析并校验：收款卡须为 {@code users.user_id = bizUserId} 对应客户在 accounts 下的卡。
     */
    public AccountEntity resolveOwnedReceiverCard(String bizUserIdRaw, String toCardNoRaw) {
        if (bizUserIdRaw == null || bizUserIdRaw.isBlank()) {
            throw new IllegalArgumentException("客户号不能为空");
        }
        String bizUserId = bizUserIdRaw.trim();
        if (!bizUserId.matches("\\d{10}")) {
            throw new IllegalArgumentException("客户号须为 10 位数字");
        }
        String normalizedTo = normalizeCardNo(toCardNoRaw);
        return accountRepository
                .findByBizUserIdAndCardNo(bizUserId, normalizedTo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "当前登录客户下不存在该收款卡号：请确认已在「开户」生成该卡，或重新登录后在下拉框选择本人银行卡。"
                        + " 他行预付卡只填「预付卡号」栏，不要选作收款卡。"));
    }

    public long resolveToUserId(String cardNo) {
        return resolveUserIdForAccount(findAccountByCardNo(cardNo));
    }

    /**
     * 外部预付卡号（可他行）：仅归一化数字，不要求存在于本行 accounts。
     */
    public String normalizePrepaidCardNo(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("预付卡号不能为空");
        }
        String s = raw.replaceAll("\\D", "");
        if (s.isEmpty()) {
            throw new IllegalArgumentException("预付卡号需包含数字");
        }
        if (s.length() < 10 || s.length() > 23) {
            throw new IllegalArgumentException("预付卡号长度应在 10～23 位数字");
        }
        return s;
    }

    public String normalizeCardNo(String cardNo) {
        if (cardNo == null) {
            return "";
        }
        String digits = cardNo.toString().replaceAll("\\D", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("卡号只能包含数字");
        }
        if (digits.length() < 12 || digits.length() > 19) {
            throw new IllegalArgumentException("卡号格式不正确");
        }
        return digits;
    }
}
