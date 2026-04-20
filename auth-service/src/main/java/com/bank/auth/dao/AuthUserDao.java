package com.bank.auth.dao;

import com.bank.auth.user.User;

import java.util.Optional;

public abstract class AuthUserDao {
    public abstract Optional<User> findByUsername(String username);

    public abstract User save(User user);
}
