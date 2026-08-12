package com.bank.merchant.repo;

import com.bank.merchant.domain.MerchantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantRepository extends JpaRepository<MerchantEntity, Long> {
    boolean existsByMerchantCode(String merchantCode);

    Optional<MerchantEntity> findByMerchantCode(String merchantCode);

    Optional<MerchantEntity> findByMerchantCodeIgnoreCase(String merchantCode);
}
