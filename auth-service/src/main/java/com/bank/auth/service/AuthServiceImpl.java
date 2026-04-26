package com.bank.auth.service;

import com.bank.auth.api.AuthDtos;
import com.bank.auth.account.AccountEntity;
import com.bank.auth.account.AccountRepository;
import com.bank.auth.dao.AuthUserDao;
import com.bank.auth.user.User;
import com.bank.auth.util.BankCardUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AuthServiceImpl extends AuthService {
    private final AuthUserDao authUserDao;
    private final AccountRepository accountRepository;

    public AuthServiceImpl(AuthUserDao authUserDao, AccountRepository accountRepository) {
        this.authUserDao = authUserDao;
        this.accountRepository = accountRepository;
    }

    @Override
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String phone = request.phone().trim();
        String bizId = request.bizUserId().trim();
        authUserDao.findByPhone(phone).ifPresent(u -> {
            throw new IllegalArgumentException("该手机号已注册");
        });
        authUserDao.findByBizUserId(bizId).ifPresent(u -> {
            throw new IllegalArgumentException("该用户ID已被占用");
        });
        authUserDao.findByIdNumber(request.idNumber().trim()).ifPresent(u -> {
            throw new IllegalArgumentException("该证件号已注册");
        });
        String cardNorm = BankCardUtil.normalizeCardNo(request.cardNo());
        if (cardNorm.length() < 12 || cardNorm.length() > 19) {
            throw new IllegalArgumentException("卡号长度应为 12~19 位");
        }
        accountRepository.findByCardNo(cardNorm).ifPresent(a -> {
            throw new IllegalArgumentException("该卡号已被绑定");
        });

        User user = new User();
        user.setBizUserId(bizId);
        user.setPhone(phone);
        user.setPassword(request.password());
        user.setFullName(request.fullName().trim());
        user.setIdNumber(request.idNumber().trim());
        user.setIdType(request.idType().trim());
        user.setAddress(request.address().trim());
        user.setNationality(request.nationality().trim());
        user.setGender(request.gender().trim());
        user.setIdExpiry(request.idExpiry());
        user.setOccupation(request.occupation().trim());
        user.setBoundCardNo(cardNorm);
        user.setCardPin(request.cardPin());
        User saved = authUserDao.save(user);

        AccountEntity acc = new AccountEntity();
        acc.setIdNumber(saved.getIdNumber());
        acc.setCardNo(cardNorm);
        acc.setBalance(BigDecimal.ZERO);
        accountRepository.save(acc);

        return new AuthDtos.AuthResponse(saved.getId(), saved.getPhone(), "token-" + saved.getId(), "注册成功");
    }

    @Override
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String phone = request.phone().trim();
        User user = authUserDao.findByPhone(phone)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!user.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("密码错误");
        }
        return new AuthDtos.AuthResponse(user.getId(), user.getPhone(), "token-" + user.getId(), "登录成功");
    }
}
