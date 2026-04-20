package com.bank.account.dao;

import com.bank.account.domain.UserEntity;
import com.bank.account.repo.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AccountUserDaoImpl extends AccountUserDao {
    private final UserRepository userRepository;

    public AccountUserDaoImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<UserEntity> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public UserEntity save(UserEntity entity) {
        return userRepository.save(entity);
    }
}
