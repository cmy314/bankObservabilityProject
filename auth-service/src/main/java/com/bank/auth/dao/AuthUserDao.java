package com.bank.auth.dao;

import com.bank.auth.user.User;

import java.util.Optional;

public abstract class AuthUserDao {
    public abstract Optional<User> findByPhone(String phone);

    public abstract Optional<User> findByBizUserId(String bizUserId);

    public abstract Optional<User> findByIdNumber(String idNumber);

    public abstract User save(User user);
}
