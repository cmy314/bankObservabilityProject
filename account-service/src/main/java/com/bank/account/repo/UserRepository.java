package com.bank.account.repo;

import com.bank.account.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByPhoneAndIdNot(String phone, Long id);

    Optional<UserEntity> findByIdNumber(String idNumber);

    Optional<UserEntity> findByBizUserId(String bizUserId);
}
