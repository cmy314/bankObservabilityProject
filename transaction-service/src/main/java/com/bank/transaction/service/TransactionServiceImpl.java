package com.bank.transaction.service;

import com.bank.transaction.api.TransactionDtos;
import com.bank.transaction.dao.TxnAccountDao;
import com.bank.transaction.dao.TxnRecordDao;
import com.bank.transaction.domain.AccountEntity;
import com.bank.transaction.domain.TransactionEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionServiceImpl extends TransactionService {
    private final TxnAccountDao txnAccountDao;
    private final TxnRecordDao txnRecordDao;

    public TransactionServiceImpl(TxnAccountDao txnAccountDao, TxnRecordDao txnRecordDao) {
        this.txnAccountDao = txnAccountDao;
        this.txnRecordDao = txnRecordDao;
    }

    @Override
    @Transactional
    public TransactionDtos.TxnResponse transfer(TransactionDtos.TransferRequest req) {
        AccountEntity from = getOrCreate(req.fromUserId());
        AccountEntity to = getOrCreate(req.toUserId());
        if (from.getBalance().compareTo(req.amount()) < 0) {
            throw new IllegalArgumentException("余额不足");
        }
        from.setBalance(from.getBalance().subtract(req.amount()));
        to.setBalance(to.getBalance().add(req.amount()));
        txnAccountDao.save(from);
        txnAccountDao.save(to);

        TransactionEntity entity = buildTxn(req.fromUserId(), req.toUserId(), req.amount(), "TRANSFER", req.remark());
        TransactionEntity saved = txnRecordDao.save(entity);
        return new TransactionDtos.TxnResponse("转账成功", saved.getId());
    }

    @Override
    @Transactional
    public TransactionDtos.TxnResponse pay(TransactionDtos.PayRequest req) {
        AccountEntity account = getOrCreate(req.userId());
        if (account.getBalance().compareTo(req.amount()) < 0) {
            throw new IllegalArgumentException("余额不足");
        }
        account.setBalance(account.getBalance().subtract(req.amount()));
        txnAccountDao.save(account);

        TransactionEntity entity = buildTxn(req.userId(), 0L, req.amount(), "PAY", req.remark());
        TransactionEntity saved = txnRecordDao.save(entity);
        return new TransactionDtos.TxnResponse("支付成功", saved.getId());
    }

    @Override
    @Transactional
    public TransactionDtos.TxnResponse refund(TransactionDtos.RefundRequest req) {
        AccountEntity account = getOrCreate(req.userId());
        account.setBalance(account.getBalance().add(req.amount()));
        txnAccountDao.save(account);

        TransactionEntity entity = buildTxn(0L, req.userId(), req.amount(), "REFUND", req.remark());
        TransactionEntity saved = txnRecordDao.save(entity);
        return new TransactionDtos.TxnResponse("退款成功", saved.getId());
    }

    private AccountEntity getOrCreate(Long userId) {
        return txnAccountDao.findByUserId(userId).orElseGet(() -> {
            AccountEntity entity = new AccountEntity();
            entity.setUserId(userId);
            entity.setBalance(BigDecimal.ZERO);
            return txnAccountDao.save(entity);
        });
    }

    private TransactionEntity buildTxn(Long fromUserId, Long toUserId, BigDecimal amount, String type, String remark) {
        TransactionEntity entity = new TransactionEntity();
        entity.setFromUserId(fromUserId);
        entity.setToUserId(toUserId);
        entity.setAmount(amount);
        entity.setType(type);
        entity.setStatus("SUCCESS");
        entity.setRemark(remark);
        return entity;
    }
}
