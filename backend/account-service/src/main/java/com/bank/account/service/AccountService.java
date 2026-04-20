package com.bank.account.service;

import com.bank.account.entity.Account;
import com.bank.account.entity.TransactionRecord;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Map<String, Object> queryBalance(Long userId) {
        Account account = accountRepository.findById(userId).orElseGet(() -> {
            Account newAccount = new Account();
            newAccount.setUserId(userId);
            newAccount.setBalance(new BigDecimal("10000.00"));
            return accountRepository.save(newAccount);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", account.getUserId());
        result.put("balance", account.getBalance());
        result.put("updatedAt", account.getUpdatedAt());
        return result;
    }

    public List<TransactionRecord> queryHistory(Long userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Map<String, Object> updateBalance(Long userId, BigDecimal amount, String type, String description) {
        Account account = accountRepository.findById(userId).orElseGet(() -> {
            Account newAccount = new Account();
            newAccount.setUserId(userId);
            newAccount.setBalance(new BigDecimal("10000.00"));
            return accountRepository.save(newAccount);
        });
        
        if (type.equals("ADD")) {
            account.setBalance(account.getBalance().add(amount));
        } else if (type.equals("SUBTRACT")) {
            if (account.getBalance().compareTo(amount) < 0) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "余额不足");
                return error;
            }
            account.setBalance(account.getBalance().subtract(amount));
        }
        
        accountRepository.save(account);
        
        TransactionRecord record = new TransactionRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setAmount(amount);
        record.setDescription(description);
        transactionRepository.save(record);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("balance", account.getBalance());
        return result;
    }
}
