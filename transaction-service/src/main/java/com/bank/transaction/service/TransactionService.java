package com.bank.transaction.service;

import com.bank.transaction.api.TransactionDtos;

public abstract class TransactionService {
    public abstract TransactionDtos.TxnResponse transfer(TransactionDtos.TransferRequest req);

    public abstract TransactionDtos.TxnResponse pay(TransactionDtos.PayRequest req);

    public abstract TransactionDtos.TxnResponse recharge(TransactionDtos.RechargeRequest req);
}
