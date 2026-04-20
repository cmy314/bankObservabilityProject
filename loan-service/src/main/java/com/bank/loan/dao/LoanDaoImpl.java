package com.bank.loan.dao;

import com.bank.loan.model.LoanRecord;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class LoanDaoImpl extends LoanDao {
    private final Map<Long, BigDecimal> creditLimitStore = new ConcurrentHashMap<>();
    private final Map<Long, List<LoanRecord>> loanStore = new ConcurrentHashMap<>();
    private final AtomicLong loanId = new AtomicLong(1);

    @Override
    public BigDecimal getCreditLimit(Long userId) {
        return creditLimitStore.computeIfAbsent(userId, key -> new BigDecimal("100000"));
    }

    @Override
    public BigDecimal getUsedAmount(Long userId) {
        return listLoans(userId).stream().map(LoanRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public LoanRecord createLoan(Long userId, BigDecimal amount, String purpose, Integer months) {
        LoanRecord record = new LoanRecord();
        record.setId(loanId.getAndIncrement());
        record.setUserId(userId);
        record.setAmount(amount);
        record.setPurpose(purpose);
        record.setMonths(months == null || months < 1 ? 12 : months);
        loanStore.computeIfAbsent(userId, key -> new ArrayList<>()).add(record);
        return record;
    }

    @Override
    public List<LoanRecord> listLoans(Long userId) {
        return loanStore.getOrDefault(userId, new ArrayList<>());
    }
}
