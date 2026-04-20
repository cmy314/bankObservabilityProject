package com.bank.account.service;

import com.bank.account.api.AccountDtos;
import com.bank.account.dao.AccountDao;
import com.bank.account.dao.AccountTxnDao;
import com.bank.account.dao.AccountUserDao;
import com.bank.account.domain.AccountEntity;
import com.bank.account.domain.TransactionEntity;
import com.bank.account.domain.UserEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountServiceImpl extends AccountService {
    private final AccountDao accountDao;
    private final AccountTxnDao accountTxnDao;
    private final AccountUserDao accountUserDao;

    public AccountServiceImpl(AccountDao accountDao, AccountTxnDao accountTxnDao, AccountUserDao accountUserDao) {
        this.accountDao = accountDao;
        this.accountTxnDao = accountTxnDao;
        this.accountUserDao = accountUserDao;
    }

    @Override
    public AccountDtos.BalanceResponse queryBalance(Long userId) {
        AccountEntity account = accountDao.findByUserId(userId)
                .orElseGet(() -> {
                    AccountEntity entity = new AccountEntity();
                    entity.setUserId(userId);
                    entity.setBalance(BigDecimal.ZERO);
                    return accountDao.save(entity);
                });
        return new AccountDtos.BalanceResponse(userId, account.getBalance());
    }

    @Override
    public AccountDtos.HistoryResponse queryHistory(Long userId) {
        List<AccountDtos.TransactionView> records = accountTxnDao
                .findTop20ByUserId(userId)
                .stream()
                .map(this::toView)
                .toList();
        return new AccountDtos.HistoryResponse(userId, records);
    }

    @Override
    public AccountDtos.CommonResponse updateProfile(AccountDtos.UpdateProfileRequest request) {
        UserEntity user = accountUserDao.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        user.setFullName(request.fullName());
        accountUserDao.save(user);
        return new AccountDtos.CommonResponse("更新成功");
    }

    private AccountDtos.TransactionView toView(TransactionEntity entity) {
        return new AccountDtos.TransactionView(
                entity.getId(),
                entity.getFromUserId(),
                entity.getToUserId(),
                entity.getAmount(),
                entity.getType(),
                entity.getStatus(),
                entity.getRemark(),
                entity.getCreatedAt()
        );
    }
}
