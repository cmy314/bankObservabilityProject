package com.bank.account.repo;

import com.bank.account.domain.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    List<TransactionEntity> findTop20ByFromUserIdOrToUserIdOrderByIdDesc(Long fromUserId, Long toUserId);
}
