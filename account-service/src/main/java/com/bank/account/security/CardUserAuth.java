package com.bank.account.security;

import com.bank.account.domain.AccountEntity;
import com.bank.account.repo.AccountRepository;
import com.bank.account.repo.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CardUserAuth {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public CardUserAuth(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    /**
     * 校验本行卡号 + 账户表卡密。他行/预付卡不在此校验，请使用「交易服务 · 充值」。
     */
    public AccountEntity verifyAndResolveAccount(String cardNo, String pin) {
        String normalized = normalizeCardNo(cardNo);
        Optional<AccountEntity> opt = accountRepository.findByCardNo(normalized);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException(
                    "本行未登记该银行卡号。若为他行预付卡，请仅在「交易服务 · 充值」填写预付卡号，不要在本页当付款卡使用。");
        }
        AccountEntity a = opt.get();
        if (a.getCardPin() == null || !a.getCardPin().equals(pin)) {
            throw new IllegalArgumentException("卡密码错误");
        }
        return a;
    }

    public long verifyAndResolveUserId(String cardNo, String pin) {
        AccountEntity a = verifyAndResolveAccount(cardNo, pin);
        return resolveUserIdForAccount(a);
    }

    public long resolveUserIdForAccount(AccountEntity a) {
        return userRepository
                .findByBizUserId(a.getBizUserId())
                .orElseThrow(() -> new IllegalArgumentException("未找到业务用户"))
                .getId();
    }

    /** 转账/收款方：仅按卡号定位账户，不验密 */
    public AccountEntity findAccountByCardNo(String cardNo) {
        String normalized = normalizeCardNo(cardNo);
        return accountRepository
                .findByCardNo(normalized)
                .orElseThrow(() -> new IllegalArgumentException(
                        "本行未登记该银行卡号，请确认卡号已开户且为纯数字 12～19 位。"));
    }

    public long resolveToUserId(String cardNo) {
        AccountEntity a = findAccountByCardNo(cardNo);
        return resolveUserIdForAccount(a);
    }

    /**
     * 仅保留数字；长度须与 {@code accounts.card_no} 一致（12～19 位）。
     */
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
