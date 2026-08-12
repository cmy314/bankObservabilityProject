package com.bank.transaction.repo;

import com.bank.transaction.domain.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByCardNo(String cardNo);

    Optional<AccountEntity> findByBizUserIdAndCardNo(String bizUserId, String cardNo);
}
