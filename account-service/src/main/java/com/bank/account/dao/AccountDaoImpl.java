package com.bank.account.dao;

import com.bank.account.domain.AccountEntity;
import com.bank.account.repo.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AccountDaoImpl extends AccountDao {
    private final AccountRepository accountRepository;

    public AccountDaoImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Optional<AccountEntity> findByUserId(Long userId) {
        return accountRepository.findByUserId(userId);
    }

    @Override
    public AccountEntity save(AccountEntity entity) {
        return accountRepository.save(entity);
    }
}
