package com.bank.loan.security;

import com.bank.loan.domain.AccountEntity;
import com.bank.loan.repo.AccountRepository;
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
                    "本行未登记该银行卡号。若为他行预付卡，请使用「交易服务 · 充值」。");
        }
        AccountEntity a = opt.get();
        if (a.getCardPin() == null || !a.getCardPin().equals(pin)) {
            throw new IllegalArgumentException("卡密码错误");
        }
        return a;
    }

    public String verifyAndResolveBizUserId(String cardNo, String pin) {
        AccountEntity a = verifyAndResolveAccount(cardNo, pin);
        String biz = a.getBizUserId();
        if (biz == null || biz.isBlank()) {
            throw new IllegalArgumentException("账户未绑定业务用户号");
        }
        biz = biz.trim();
        Long cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE user_id = ?",
                Long.class,
                biz);
        if (cnt == null || cnt == 0) {
            throw new IllegalArgumentException("未找到业务用户");
        }
        return biz;
    }

    public long verifyAndResolveUserId(String cardNo, String pin) {
        AccountEntity a = verifyAndResolveAccount(cardNo, pin);
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE user_id = ? LIMIT 1",
                    Long.class,
                    a.getBizUserId());
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("未找到业务用户");
        }
    }

    public String normalizeCardNo(String cardNo) {
        if (cardNo == null) {
            return "";
        }
        String digits = cardNo.toString().replaceAll("\\D", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("卡号需包含数字");
        }
        if (digits.length() < 12 || digits.length() > 19) {
            throw new IllegalArgumentException("卡号须为 12～19 位数字");
        }
        return digits;
    }
}
