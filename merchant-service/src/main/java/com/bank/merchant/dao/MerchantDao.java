package com.bank.merchant.dao;

import com.bank.merchant.model.MerchantRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public abstract class MerchantDao {
    public abstract MerchantRecord create(String name, String category, String contact, String phone);

    public abstract Optional<MerchantRecord> findById(Long merchantId);

    public abstract MerchantRecord saveRate(Long merchantId, BigDecimal feeRate);

    public abstract List<MerchantRecord> list();
}
