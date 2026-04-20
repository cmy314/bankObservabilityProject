package com.bank.auth.dao;

import com.bank.auth.user.User;
import com.bank.auth.user.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AuthUserDaoImpl extends AuthUserDao {
    private final UserRepository userRepository;

    public AuthUserDaoImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }
}
