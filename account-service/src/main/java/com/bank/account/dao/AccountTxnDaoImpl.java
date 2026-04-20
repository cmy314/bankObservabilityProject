package com.bank.account.dao;

import com.bank.account.domain.TransactionEntity;
import com.bank.account.repo.TransactionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AccountTxnDaoImpl extends AccountTxnDao {
    private final TransactionRepository transactionRepository;

    public AccountTxnDaoImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<TransactionEntity> findTop20ByUserId(Long userId) {
        return transactionRepository.findTop20ByFromUserIdOrToUserIdOrderByIdDesc(userId, userId);
    }
}
