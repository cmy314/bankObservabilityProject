package com.bank.account.dao;

import com.bank.account.domain.UserEntity;

import java.util.Optional;

public abstract class AccountUserDao {
    public abstract Optional<UserEntity> findById(Long id);

    public abstract UserEntity save(UserEntity entity);
}
