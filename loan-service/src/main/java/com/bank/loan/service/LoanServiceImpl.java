package com.bank.loan.service;

import com.bank.loan.api.LoanDtos;
import com.bank.loan.domain.LoanCreditLimitEntity;
import com.bank.loan.domain.LoanEntity;
import com.bank.loan.repo.LoanCreditLimitRepository;
import com.bank.loan.repo.LoanRepository;
import com.bank.loan.security.CardUserAuth;
import com.bank.loan.workload.WorkloadInjector;
import com.bank.loan.workload.WorkloadProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanServiceImpl extends LoanService {
    private static final BigDecimal DEFAULT_ANNUAL_RATE = new BigDecimal("0.072");
    private static final BigDecimal DEFAULT_CREDIT_LIMIT = new BigDecimal("100000");

    private final LoanCreditLimitRepository loanCreditLimitRepository;
    private final LoanRepository loanRepository;
    private final CardUserAuth cardUserAuth;
    private final WorkloadInjector workloadInjector;

    public LoanServiceImpl(
            LoanCreditLimitRepository loanCreditLimitRepository,
            LoanRepository loanRepository,
            CardUserAuth cardUserAuth,
            WorkloadInjector workloadInjector) {
        this.loanCreditLimitRepository = loanCreditLimitRepository;
        this.loanRepository = loanRepository;
        this.cardUserAuth = cardUserAuth;
        this.workloadInjector = workloadInjector;
    }

    /**
     * 首次授信查询/借款时若尚无授信行，则写入默认额度与利率，保证 loan_credit_limits 可维护、可随业务落库。
     */
    private LoanCreditLimitEntity ensureCreditProfile(String bizUserId) {
        return loanCreditLimitRepository.findByBizUserId(bizUserId).orElseGet(() -> {
            LoanCreditLimitEntity e = new LoanCreditLimitEntity();
            e.setBizUserId(bizUserId);
            e.setCreditLimit(DEFAULT_CREDIT_LIMIT);
            e.setAnnualRate(DEFAULT_ANNUAL_RATE);
            e.setStatus("ACTIVE");
            return loanCreditLimitRepository.save(e);
        });
    }

    @Override
    public LoanDtos.CreditLimitResponse creditLimit(LoanDtos.CreditLimitRequest request) {
        workloadInjector.apply(WorkloadProfile.LOAN_CREDIT);
        String bizUserId = cardUserAuth.verifyAndResolveBizUserId(request.cardNo(), request.pin());
        String cardNo = cardUserAuth.normalizeCardNo(request.cardNo());

        LoanCreditLimitEntity profile = ensureCreditProfile(bizUserId);
        BigDecimal limit = profile.getCreditLimit();
        BigDecimal annualRate = profile.getAnnualRate();

        BigDecimal used = loanRepository.sumPrincipalByBizUserId(bizUserId);
        BigDecimal available = limit.subtract(used);
        BigDecimal utilization = limit.signum() == 0
                ? BigDecimal.ZERO
                : used.divide(limit, 4, RoundingMode.HALF_UP);
        String level = creditLevel(utilization);
        return new LoanDtos.CreditLimitResponse(
                cardNo,
                bizUserId,
                limit,
                used,
                available,
                level,
                annualRate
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
    @Transactional
    public LoanDtos.BorrowResponse borrow(LoanDtos.BorrowRequest request) {
        workloadInjector.apply(WorkloadProfile.LOAN_BORROW);
        String bizUserId = cardUserAuth.verifyAndResolveBizUserId(request.cardNo(), request.pin());
        LoanCreditLimitEntity profile = ensureCreditProfile(bizUserId);
        BigDecimal limit = profile.getCreditLimit();
        BigDecimal annualRate = profile.getAnnualRate();

        BigDecimal used = loanRepository.sumPrincipalByBizUserId(bizUserId);
        BigDecimal available = limit.subtract(used);
        if (request.amount().compareTo(available) > 0) {
            throw new IllegalArgumentException("授信额度不足");
        }
        int months = request.months() == null || request.months() < 1 ? 12 : request.months();

        LoanEntity loan = new LoanEntity();
        loan.setBizUserId(bizUserId);
        loan.setPrincipal(request.amount());
        loan.setPurpose(request.purpose() != null ? request.purpose() : "");
        loan.setTermMonths(months);
        loan.setAnnualRate(annualRate);
        loan.setStatus("APPROVED");
        LoanEntity saved = loanRepository.save(loan);

        BigDecimal monthlyRate = annualRate.divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);
        return new LoanDtos.BorrowResponse(
                "借款申请成功",
                saved.getId(),
                available.subtract(request.amount()),
                request.amount(),
                monthlyRate.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP),
                "APPROVED"
        );
    }

    @Override
    public LoanDtos.RepaymentPlanResponse repaymentPlan(LoanDtos.RepaymentPlanRequest request) {
        workloadInjector.apply(WorkloadProfile.LOAN_REPAY_PLAN);
        String bizUserId = cardUserAuth.verifyAndResolveBizUserId(request.cardNo(), request.pin());
        String cardNo = cardUserAuth.normalizeCardNo(request.cardNo());
        List<LoanEntity> loans = loanRepository.findByBizUserIdOrderByIdAsc(bizUserId);
        List<LoanDtos.RepaymentItem> items = new ArrayList<>();
        LocalDate base = LocalDate.now().withDayOfMonth(1).plusMonths(1);
        for (LoanEntity loan : loans) {
            int months = Math.max(1, loan.getTermMonths());
            BigDecimal principalEach = loan.getPrincipal().divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
            BigDecimal monthlyInterest = loan.getPrincipal().multiply(new BigDecimal("0.006")).setScale(2, RoundingMode.HALF_UP);
            for (int i = 1; i <= months; i++) {
                BigDecimal principal = (i == months)
                        ? loan.getPrincipal().subtract(principalEach.multiply(new BigDecimal(months - 1)))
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
        return new LoanDtos.RepaymentPlanResponse(cardNo, bizUserId, items);
    }
}
