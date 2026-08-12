package com.bank.loan.repo;

import com.bank.loan.domain.LoanCreditLimitEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoanCreditLimitRepository extends JpaRepository<LoanCreditLimitEntity, Long> {
    Optional<LoanCreditLimitEntity> findByBizUserId(String bizUserId);
}
