package com.bank.transaction.dao;

import com.bank.transaction.domain.TransactionEntity;
import com.bank.transaction.repo.TransactionRepository;
import org.springframework.stereotype.Repository;

@Repository
public class TxnRecordDaoImpl extends TxnRecordDao {
    private final TransactionRepository transactionRepository;

    public TxnRecordDaoImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public TransactionEntity save(TransactionEntity entity) {
        return transactionRepository.save(entity);
    }
}
