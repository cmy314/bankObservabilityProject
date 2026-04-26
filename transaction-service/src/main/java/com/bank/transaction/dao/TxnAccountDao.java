package com.bank.transaction.dao;

import com.bank.transaction.domain.AccountEntity;

import java.util.Optional;

public abstract class TxnAccountDao {
    public abstract Optional<AccountEntity> findById(Long id);

    public abstract AccountEntity save(AccountEntity entity);
}
