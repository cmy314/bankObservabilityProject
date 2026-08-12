package com.bank.loan.repo;

import com.bank.loan.domain.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LoanRepository extends JpaRepository<LoanEntity, Long> {

    List<LoanEntity> findByBizUserIdOrderByIdAsc(String bizUserId);

    @Query("SELECT COALESCE(SUM(l.principal), 0) FROM LoanEntity l WHERE l.bizUserId = :bizUserId")
    BigDecimal sumPrincipalByBizUserId(@Param("bizUserId") String bizUserId);
}
