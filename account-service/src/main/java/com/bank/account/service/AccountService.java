package com.bank.account.service;

import com.bank.account.api.AccountDtos;

public abstract class AccountService {
    public abstract AccountDtos.BalanceResponse queryBalance(Long userId);

    public abstract AccountDtos.HistoryResponse queryHistory(Long userId);

    public abstract AccountDtos.CommonResponse updateProfile(AccountDtos.UpdateProfileRequest request);
}
