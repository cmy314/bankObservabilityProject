package com.bank.auth.service;

import com.bank.auth.api.AuthDtos;
import com.bank.auth.account.AccountEntity;
import com.bank.auth.account.AccountRepository;
import com.bank.auth.config.BankAuthProperties;
import com.bank.auth.dao.AuthUserDao;
import com.bank.auth.user.User;
import com.bank.auth.util.BankCardUtil;
import com.bank.auth.workload.WorkloadInjector;
import com.bank.auth.workload.WorkloadProfile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthServiceImpl extends AuthService {
    private static final int CARD_LEN = 16;
    private static final int MAX_ATTEMPTS = 30;
    /** 10 位纯数字 user_id，范围 [0000000000, 9999999999] */
    private static final long BIZ_USER_ID_MAX_EXCLUSIVE = 10_000_000_000L;

    private final AuthUserDao authUserDao;
    private final AccountRepository accountRepository;
    private final BankAuthProperties bankAuthProperties;
    private final WorkloadInjector workloadInjector;

    public AuthServiceImpl(
            AuthUserDao authUserDao,
            AccountRepository accountRepository,
            BankAuthProperties bankAuthProperties,
            WorkloadInjector workloadInjector) {
        this.authUserDao = authUserDao;
        this.accountRepository = accountRepository;
        this.bankAuthProperties = bankAuthProperties;
        this.workloadInjector = workloadInjector;
    }

    @Override
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        workloadInjector.apply(WorkloadProfile.AUTH_REGISTER);
        String phone = request.phone().trim();
        authUserDao.findByPhone(phone).ifPresent(u -> {
            throw new IllegalArgumentException("该手机号已注册");
        });
        String idNumber = request.idNumber().trim();
        authUserDao.findByIdNumber(idNumber).ifPresent(u -> {
            throw new IllegalArgumentException("该证件号已注册");
        });

        String bizId = allocateBizUserId();
        User user = new User();
        user.setBizUserId(bizId);
        user.setPhone(phone);
        user.setPassword(request.password());
        user.setFullName(request.fullName().trim());
        user.setIdNumber(idNumber);
        user.setIdType(request.idType().trim());
        user.setAddress(request.address().trim());
        user.setNationality(request.nationality().trim());
        user.setGender(request.gender().trim());
        user.setIdExpiry(request.idExpiry());
        user.setOccupation(request.occupation().trim());
        User saved = authUserDao.save(user);

        return new AuthDtos.AuthResponse(
                saved.getId(),
                saved.getPhone(),
                "token-" + saved.getId(),
                "注册成功",
                saved.getBizUserId(),
                bankAuthProperties.isAdminPhone(saved.getPhone()));
    }

    @Override
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        workloadInjector.apply(WorkloadProfile.AUTH_LOGIN);
        String phone = request.phone().trim();
        User user = authUserDao.findByPhone(phone)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!user.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("密码错误");
        }
        return new AuthDtos.AuthResponse(
                user.getId(),
                user.getPhone(),
                "token-" + user.getId(),
                "登录成功",
                user.getBizUserId(),
                bankAuthProperties.isAdminPhone(user.getPhone()));
    }

    @Override
    @Transactional
    public AuthDtos.OpenAccountResponse openAccount(AuthDtos.OpenAccountRequest request) {
        workloadInjector.apply(WorkloadProfile.AUTH_OPEN_ACCOUNT);
        if (!request.password().equals(request.confirmPassword())) {
            return new AuthDtos.OpenAccountResponse(null, "FAILED", "两次输入的密码不一致");
        }
        String phone = request.phone().trim();
        String idNumber = request.idNumber().trim();
        User user = authUserDao.findByPhone(phone)
                .orElse(null);
        if (user == null) {
            return new AuthDtos.OpenAccountResponse(null, "FAILED", "该手机号未注册，请先完成用户注册");
        }
        if (!user.getIdNumber().equals(idNumber)) {
            return new AuthDtos.OpenAccountResponse(null, "FAILED", "证件号与绑定手机号不一致");
        }
        if (!user.getPassword().equals(request.password())) {
            return new AuthDtos.OpenAccountResponse(null, "FAILED", "密码错误");
        }

        try {
            String cardNo = allocateUniqueCardNo();
            AccountEntity acc = new AccountEntity();
            acc.setBizUserId(user.getBizUserId());
            acc.setIdNumber(user.getIdNumber());
            acc.setCardNo(cardNo);
            acc.setCardPin(request.password());
            acc.setBalance(BigDecimal.ZERO);
            accountRepository.save(acc);

            return new AuthDtos.OpenAccountResponse(cardNo, "SUCCESS", "开户成功");
        } catch (DataAccessException ex) {
            Throwable root = ex.getMostSpecificCause();
            String msg = root != null ? root.getMessage() : ex.getMessage();
            return new AuthDtos.OpenAccountResponse(
                    null,
                    "FAILED",
                    msg != null ? msg : "开户数据保存失败，请检查 accounts 表是否包含 user_id、id_number、card_no、card_pin、balance");
        }
    }

    private String allocateUniqueCardNo() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String candidate = BankCardUtil.randomNumericCard(CARD_LEN);
            if (accountRepository.findByCardNo(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("系统繁忙，请稍后重试开户");
    }

    private String allocateBizUserId() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            long v = ThreadLocalRandom.current().nextLong(0L, BIZ_USER_ID_MAX_EXCLUSIVE);
            String candidate = String.format("%010d", v);
            if (authUserDao.findByBizUserId(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("无法生成用户ID，请稍后重试");
    }
}
