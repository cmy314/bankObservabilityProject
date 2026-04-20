package com.bank.transaction.dao;

import com.bank.transaction.domain.TransactionEntity;

public abstract class TxnRecordDao {
    public abstract TransactionEntity save(TransactionEntity entity);
}
