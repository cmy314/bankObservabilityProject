package com.bank.transaction.dao;

import com.bank.transaction.domain.AccountEntity;
import com.bank.transaction.repo.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TxnAccountDaoImpl extends TxnAccountDao {
    private final AccountRepository accountRepository;

    public TxnAccountDaoImpl(AccountRepository accountRepository) {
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
