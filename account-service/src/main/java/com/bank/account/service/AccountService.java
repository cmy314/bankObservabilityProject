package com.bank.account.service;

import com.bank.account.api.AccountDtos;

public abstract class AccountService {
    public abstract AccountDtos.BalanceResponse queryBalance(AccountDtos.BalanceRequest request);

    public abstract AccountDtos.HistoryResponse queryHistory(AccountDtos.HistoryRequest request);

    public abstract AccountDtos.ProfileResponse getProfile(AccountDtos.ProfileQueryRequest request);

    public abstract AccountDtos.CommonResponse updateProfile(AccountDtos.UpdateProfileRequest request);

    public abstract AccountDtos.IdNumberCardsResponse listCardsByUserId(AccountDtos.UserIdCardsRequest request);
}
