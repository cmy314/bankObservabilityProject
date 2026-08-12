package com.bank.account.repo;

import com.bank.account.domain.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    List<AccountEntity> findByBizUserIdOrderByIdAsc(String bizUserId);

    Optional<AccountEntity> findByCardNo(String cardNo);
}
