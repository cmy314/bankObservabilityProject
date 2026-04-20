package com.bank.merchant.dao;

import com.bank.merchant.model.MerchantRecord;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class MerchantDaoImpl extends MerchantDao {
    private final ConcurrentHashMap<Long, MerchantRecord> store = new ConcurrentHashMap<>();
    private final AtomicLong merchantId = new AtomicLong(1000);

    @Override
    public MerchantRecord create(String name, String category, String contact, String phone) {
        MerchantRecord record = new MerchantRecord();
        record.setId(merchantId.getAndIncrement());
        record.setName(name);
        record.setCategory(category);
        record.setContact(contact == null ? "" : contact);
        record.setPhone(phone == null ? "" : phone);
        record.setFeeRate(new BigDecimal("0.006"));
        store.put(record.getId(), record);
        return record;
    }

    @Override
    public Optional<MerchantRecord> findById(Long merchantId) {
        return Optional.ofNullable(store.get(merchantId));
    }

    @Override
    public MerchantRecord saveRate(Long merchantId, BigDecimal feeRate) {
        MerchantRecord record = findById(merchantId).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        record.setFeeRate(feeRate);
        store.put(merchantId, record);
        return record;
    }

    @Override
    public List<MerchantRecord> list() {
        return new ArrayList<>(store.values());
    }
}
