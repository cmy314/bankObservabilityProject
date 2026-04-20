package com.bank.account.dao;

import com.bank.account.domain.AccountEntity;

import java.util.Optional;

public abstract class AccountDao {
    public abstract Optional<AccountEntity> findByUserId(Long userId);

    public abstract AccountEntity save(AccountEntity entity);
}
