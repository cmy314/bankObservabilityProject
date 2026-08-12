package com.bank.account.repo;

import com.bank.account.domain.TransactionEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query("SELECT t FROM TransactionEntity t WHERE t.fromAccountId IN :ids OR t.toAccountId IN :ids ORDER BY t.id DESC")
    List<TransactionEntity> findRecentByAccountIds(@Param("ids") List<Long> ids, Pageable pageable);
}
