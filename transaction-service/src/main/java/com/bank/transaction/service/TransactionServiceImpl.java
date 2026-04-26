package com.bank.transaction.service;

import com.bank.transaction.api.TransactionDtos;
import com.bank.transaction.dao.TxnAccountDao;
import com.bank.transaction.dao.TxnRecordDao;
import com.bank.transaction.domain.AccountEntity;
import com.bank.transaction.domain.TransactionEntity;
import com.bank.transaction.security.CardUserAuth;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TransactionServiceImpl extends TransactionService {
    private final TxnAccountDao txnAccountDao;
    private final TxnRecordDao txnRecordDao;
    private final CardUserAuth cardUserAuth;
    private final RestTemplate restTemplate = new RestTemplate();

    public TransactionServiceImpl(
            TxnAccountDao txnAccountDao,
            TxnRecordDao txnRecordDao,
            CardUserAuth cardUserAuth) {
        this.txnAccountDao = txnAccountDao;
        this.txnRecordDao = txnRecordDao;
        this.cardUserAuth = cardUserAuth;
    }

    @Override
    @Transactional
    public TransactionDtos.TxnResponse transfer(TransactionDtos.TransferRequest req) {
        AccountEntity from = cardUserAuth.verifyAndResolveAccount(req.fromCardNo(), req.pin());
        AccountEntity to = cardUserAuth.findAccountByCardNo(req.toCardNo());

        if (from.getBalance().compareTo(req.amount()) < 0) {
            throw new IllegalArgumentException("余额不足");
        }
        from.setBalance(from.getBalance().subtract(req.amount()));
        to.setBalance(to.getBalance().add(req.amount()));
        txnAccountDao.save(from);
        txnAccountDao.save(to);

        TransactionEntity entity = buildTxn(
                cardUserAuth.resolveUserIdForAccount(from),
                cardUserAuth.resolveUserIdForAccount(to),
                from.getId(),
                to.getId(),
                req.amount(),
                "TRANSFER",
                req.remark());
        TransactionEntity saved = txnRecordDao.save(entity);
        return new TransactionDtos.TxnResponse("转账成功", saved.getId());
    }

    @Override
    @Transactional
    public TransactionDtos.TxnResponse pay(TransactionDtos.PayRequest req) {
        AccountEntity account = cardUserAuth.verifyAndResolveAccount(req.cardNo(), req.pin());
        if (account.getBalance().compareTo(req.amount()) < 0) {
            throw new IllegalArgumentException("余额不足");
        }
        account.setBalance(account.getBalance().subtract(req.amount()));
        txnAccountDao.save(account);

        TransactionEntity entity = buildTxn(
                cardUserAuth.resolveUserIdForAccount(account),
                0L,
                account.getId(),
                null,
                req.amount(),
                "PAY",
                req.remark());
        entity.setMerchantId(req.merchantId());
        TransactionEntity saved = txnRecordDao.save(entity);

        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("merchantId", req.merchantId());
            body.put("amount", req.amount());
            body.put("transactionId", saved.getId());
            body.put("remark", req.remark() != null ? req.remark() : "");
            restTemplate.postForEntity("http://localhost:8087/recordPayment", body, Void.class);
        } catch (Exception ex) {
            throw new IllegalArgumentException("商户不存在或商户服务不可用");
        }
        return new TransactionDtos.TxnResponse("支付成功", saved.getId());
    }

    private TransactionEntity buildTxn(
            Long fromUserId,
            Long toUserId,
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String type,
            String remark) {
        TransactionEntity entity = new TransactionEntity();
        entity.setFromUserId(fromUserId);
        entity.setToUserId(toUserId);
        entity.setFromAccountId(fromAccountId);
        entity.setToAccountId(toAccountId);
        entity.setAmount(amount);
        entity.setType(type);
        entity.setStatus("SUCCESS");
        entity.setRemark(remark != null ? remark : "");
        return entity;
    }
}
