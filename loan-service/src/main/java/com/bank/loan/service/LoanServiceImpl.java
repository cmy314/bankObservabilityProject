package com.bank.loan.service;

import com.bank.loan.api.LoanDtos;
import com.bank.loan.dao.LoanDao;
import com.bank.loan.model.LoanRecord;
import com.bank.loan.security.CardUserAuth;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanServiceImpl extends LoanService {
    private static final BigDecimal DEFAULT_ANNUAL_RATE = new BigDecimal("0.072");

    private final LoanDao loanDao;
    private final CardUserAuth cardUserAuth;

    public LoanServiceImpl(LoanDao loanDao, CardUserAuth cardUserAuth) {
        this.loanDao = loanDao;
        this.cardUserAuth = cardUserAuth;
    }

    @Override
    public LoanDtos.CreditLimitResponse creditLimit(LoanDtos.CreditLimitRequest request) {
        long userId = cardUserAuth.verifyAndResolveUserId(request.cardNo(), request.pin());
        String cardNo = cardUserAuth.normalizeCardNo(request.cardNo());

        BigDecimal limit = loanDao.getCreditLimit(userId);
        BigDecimal used = loanDao.getUsedAmount(userId);
        BigDecimal available = limit.subtract(used);
        BigDecimal utilization = limit.signum() == 0
                ? BigDecimal.ZERO
                : used.divide(limit, 4, RoundingMode.HALF_UP);
        String level = creditLevel(utilization);
        return new LoanDtos.CreditLimitResponse(
                cardNo,
                userId,
                limit,
                used,
                available,
                level,
                DEFAULT_ANNUAL_RATE
        );
    }

    private static String creditLevel(BigDecimal utilization) {
        if (utilization.compareTo(new BigDecimal("0.7")) >= 0) {
            return "B";
        }
        if (utilization.compareTo(new BigDecimal("0.4")) >= 0) {
            return "A";
        }
        return "AA";
    }

    @Override
    public LoanDtos.BorrowResponse borrow(LoanDtos.BorrowRequest request) {
        long userId = cardUserAuth.verifyAndResolveUserId(request.cardNo(), request.pin());
        BigDecimal limit = loanDao.getCreditLimit(userId);
        BigDecimal used = loanDao.getUsedAmount(userId);
        BigDecimal available = limit.subtract(used);
        if (request.amount().compareTo(available) > 0) {
            throw new IllegalArgumentException("授信额度不足");
        }
        LoanRecord record = loanDao.createLoan(userId, request.amount(), request.purpose(), request.months());
        BigDecimal monthlyRate = DEFAULT_ANNUAL_RATE.divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);
        return new LoanDtos.BorrowResponse(
                "借款申请成功",
                record.getId(),
                available.subtract(request.amount()),
                request.amount(),
                monthlyRate.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP),
                "APPROVED"
        );
    }

    @Override
    public LoanDtos.RepaymentPlanResponse repaymentPlan(LoanDtos.RepaymentPlanRequest request) {
        long userId = cardUserAuth.verifyAndResolveUserId(request.cardNo(), request.pin());
        String cardNo = cardUserAuth.normalizeCardNo(request.cardNo());
        List<LoanRecord> loans = loanDao.listLoans(userId);
        List<LoanDtos.RepaymentItem> items = new ArrayList<>();
        LocalDate base = LocalDate.now().withDayOfMonth(1).plusMonths(1);
        for (LoanRecord loan : loans) {
            int months = Math.max(1, loan.getMonths());
            BigDecimal principalEach = loan.getAmount().divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
            BigDecimal monthlyInterest = loan.getAmount().multiply(new BigDecimal("0.006")).setScale(2, RoundingMode.HALF_UP);
            for (int i = 1; i <= months; i++) {
                BigDecimal principal = (i == months)
                        ? loan.getAmount().subtract(principalEach.multiply(new BigDecimal(months - 1)))
                        : principalEach;
                BigDecimal total = principal.add(monthlyInterest);
                LocalDate due = base.plusMonths(i - 1L);
                items.add(new LoanDtos.RepaymentItem(
                        loan.getId(),
                        i,
                        principal,
                        monthlyInterest,
                        total,
                        due.toString(),
                        "PENDING"
                ));
            }
        }
        return new LoanDtos.RepaymentPlanResponse(cardNo, userId, items);
    }
}
