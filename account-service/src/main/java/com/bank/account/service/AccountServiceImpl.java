package com.bank.account.service;

import com.bank.account.api.AccountDtos;
import com.bank.account.dao.AccountTxnDao;
import com.bank.account.dao.AccountUserDao;
import com.bank.account.domain.AccountEntity;
import com.bank.account.domain.TransactionEntity;
import com.bank.account.domain.UserEntity;
import com.bank.account.repo.AccountRepository;
import com.bank.account.repo.UserRepository;
import com.bank.account.security.CardUserAuth;
import com.bank.account.workload.WorkloadInjector;
import com.bank.account.workload.WorkloadProfile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountServiceImpl extends AccountService {
    private final AccountTxnDao accountTxnDao;
    private final AccountUserDao accountUserDao;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CardUserAuth cardUserAuth;
    private final WorkloadInjector workloadInjector;

    public AccountServiceImpl(
            AccountTxnDao accountTxnDao,
            AccountUserDao accountUserDao,
            UserRepository userRepository,
            AccountRepository accountRepository,
            CardUserAuth cardUserAuth,
            WorkloadInjector workloadInjector) {
        this.accountTxnDao = accountTxnDao;
        this.accountUserDao = accountUserDao;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.cardUserAuth = cardUserAuth;
        this.workloadInjector = workloadInjector;
    }

    @Override
    public AccountDtos.BalanceResponse queryBalance(AccountDtos.BalanceRequest request) {
        workloadInjector.apply(request.workloadProfile(), WorkloadProfile.ACCT_INQUIRY);
        AccountEntity acc = cardUserAuth.verifyAndResolveAccount(request.cardNo(), request.pin());
        String cardNo = cardUserAuth.normalizeCardNo(request.cardNo());
        return new AccountDtos.BalanceResponse(cardNo, acc.getBizUserId(), acc.getBalance());
    }

    @Override
    public AccountDtos.HistoryResponse queryHistory(AccountDtos.HistoryRequest request) {
        workloadInjector.apply(request.workloadProfile(), WorkloadProfile.ACCT_HISTORY);
        AccountEntity acc = cardUserAuth.verifyAndResolveAccount(request.cardNo(), request.pin());
        long internalUserId = cardUserAuth.resolveUserIdForAccount(acc);
        String cardNo = cardUserAuth.normalizeCardNo(request.cardNo());
        List<AccountDtos.TransactionView> records = accountTxnDao
                .findTop20ByUserId(internalUserId)
                .stream()
                .map(this::toView)
                .toList();
        return new AccountDtos.HistoryResponse(cardNo, acc.getBizUserId(), records);
    }

    @Override
    public AccountDtos.ProfileResponse getProfile(AccountDtos.ProfileQueryRequest request) {
        workloadInjector.apply(null, WorkloadProfile.ACCT_PROFILE);
        UserEntity user = userRepository.findByBizUserId(request.bizUserId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        List<AccountDtos.CardOption> cards = accountRepository
                .findByBizUserIdOrderByIdAsc(user.getBizUserId())
                .stream()
                .map(a -> new AccountDtos.CardOption(a.getCardNo()))
                .toList();
        return new AccountDtos.ProfileResponse(
                user.getFullName(),
                user.getIdNumber(),
                user.getIdType(),
                user.getPhone(),
                user.getAddress(),
                user.getNationality(),
                user.getGender(),
                user.getIdExpiry(),
                user.getOccupation(),
                cards
        );
    }

    @Override
    public AccountDtos.CommonResponse updateProfile(AccountDtos.UpdateProfileRequest request) {
        workloadInjector.apply(null, WorkloadProfile.ACCT_UPDATE);
        UserEntity user = userRepository.findByBizUserId(request.bizUserId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        String phone = request.phone().trim();
        userRepository
                .findByPhoneAndIdNot(phone, user.getId())
                .ifPresent(u -> {
                    throw new IllegalArgumentException("该手机号已被其他用户使用");
                });
        user.setPhone(phone);
        user.setAddress(request.address().trim());
        user.setNationality(request.nationality().trim());
        user.setGender(request.gender().trim());
        user.setIdExpiry(request.idExpiry());
        user.setOccupation(request.occupation().trim());
        accountUserDao.save(user);
        return new AccountDtos.CommonResponse("更新成功");
    }

    @Override
    public AccountDtos.IdNumberCardsResponse listCardsByUserId(AccountDtos.UserIdCardsRequest request) {
        workloadInjector.apply(null, WorkloadProfile.ACCT_PROFILE);
        if (request.bizUserId() == null || request.bizUserId().isBlank()) {
            return new AccountDtos.IdNumberCardsResponse(List.of());
        }
        UserEntity u = userRepository
                .findByBizUserId(request.bizUserId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        List<AccountDtos.CardOption> list = accountRepository
                .findByBizUserIdOrderByIdAsc(u.getBizUserId())
                .stream()
                .map(a -> new AccountDtos.CardOption(a.getCardNo()))
                .toList();
        return new AccountDtos.IdNumberCardsResponse(list);
    }

    private AccountDtos.TransactionView toView(TransactionEntity entity) {
        return new AccountDtos.TransactionView(
                entity.getId(),
                entity.getFromAccountId(),
                entity.getToAccountId(),
                entity.getAmount(),
                entity.getType(),
                entity.getStatus(),
                entity.getRemark(),
                entity.getCreatedAt()
        );
    }
}
