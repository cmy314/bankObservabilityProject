package com.bank.account.dao;

import com.bank.account.domain.TransactionEntity;

import java.util.List;

public abstract class AccountTxnDao {
    public abstract List<TransactionEntity> findTop20ByUserId(Long userId);
}
