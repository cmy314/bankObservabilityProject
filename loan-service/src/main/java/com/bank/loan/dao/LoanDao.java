package com.bank.loan.dao;

import com.bank.loan.model.LoanRecord;

import java.math.BigDecimal;
import java.util.List;

public abstract class LoanDao {
    public abstract BigDecimal getCreditLimit(Long userId);

    public abstract BigDecimal getUsedAmount(Long userId);

    public abstract LoanRecord createLoan(Long userId, BigDecimal amount, String purpose, Integer months);

    public abstract List<LoanRecord> listLoans(Long userId);
}
