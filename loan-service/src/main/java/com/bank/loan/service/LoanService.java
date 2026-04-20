package com.bank.loan.service;

import com.bank.loan.api.LoanDtos;

public abstract class LoanService {
    public abstract LoanDtos.CreditLimitResponse creditLimit(LoanDtos.CreditLimitRequest request);

    public abstract LoanDtos.BorrowResponse borrow(LoanDtos.BorrowRequest request);

    public abstract LoanDtos.RepaymentPlanResponse repaymentPlan(LoanDtos.RepaymentPlanRequest request);
}
