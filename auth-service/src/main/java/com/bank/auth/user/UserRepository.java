package com.bank.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);

    Optional<User> findByBizUserId(String bizUserId);

    Optional<User> findByIdNumber(String idNumber);
}
