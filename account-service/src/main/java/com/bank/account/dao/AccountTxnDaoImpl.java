package com.bank.account.dao;

import com.bank.account.domain.AccountEntity;
import com.bank.account.domain.TransactionEntity;
import com.bank.account.domain.UserEntity;
import com.bank.account.repo.AccountRepository;
import com.bank.account.repo.TransactionRepository;
import com.bank.account.repo.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AccountTxnDaoImpl extends AccountTxnDao {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public AccountTxnDaoImpl(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    public List<TransactionEntity> findTop20ByUserId(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        List<Long> accountIds = accountRepository.findByBizUserIdOrderByIdAsc(user.getBizUserId()).stream()
                .map(AccountEntity::getId)
                .toList();
        if (accountIds.isEmpty()) {
            return List.of();
        }
        return transactionRepository.findRecentByAccountIds(accountIds, PageRequest.of(0, 20));
    }
}
