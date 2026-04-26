package com.bank.merchant.service;

import com.bank.merchant.api.MerchantDtos;
import com.bank.merchant.dao.MerchantDao;
import com.bank.merchant.model.MerchantRecord;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class MerchantServiceImpl extends MerchantService {
    private final MerchantDao merchantDao;
    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<MerchantDtos.SettlementLedgerRow>> payLedger = new ConcurrentHashMap<>();
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public MerchantServiceImpl(MerchantDao merchantDao) {
        this.merchantDao = merchantDao;
    }

    @Override
    public MerchantDtos.OnboardResponse onboard(MerchantDtos.OnboardRequest request) {
        MerchantRecord record = merchantDao.create(
                request.merchantName(),
                request.category(),
                request.contact(),
                request.phone()
        );
        return new MerchantDtos.OnboardResponse(
                record.getId(),
                record.getName(),
                "ONBOARDED",
                record.getCategory(),
                record.getContact(),
                record.getPhone()
        );
    }

    @Override
    public MerchantDtos.RateConfigResponse rateConfig(MerchantDtos.RateConfigRequest request) {
        MerchantRecord record = merchantDao.saveRate(request.merchantId(), request.feeRate());
        return new MerchantDtos.RateConfigResponse(record.getId(), record.getFeeRate(), "费率更新成功");
    }

    @Override
    public MerchantDtos.SettlementResponse settlement(MerchantDtos.SettlementRequest request) {
        MerchantRecord record = merchantDao.findById(request.merchantId()).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        BigDecimal fee = request.amount().multiply(record.getFeeRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal settleAmount = request.amount().subtract(fee);
        return new MerchantDtos.SettlementResponse(record.getId(), settleAmount, "T+1", "SETTLING", fee);
    }

    @Override
    public MerchantDtos.MerchantListResponse merchantList() {
        List<MerchantDtos.MerchantRow> rows = merchantDao.list().stream()
                .map(item -> new MerchantDtos.MerchantRow(
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getFeeRate(),
                        "ACTIVE",
                        item.getContact(),
                        item.getPhone()
                ))
                .toList();
        return new MerchantDtos.MerchantListResponse(rows);
    }

    @Override
    public MerchantDtos.RateTableResponse rateTable(MerchantDtos.RateTableRequest request) {
        MerchantRecord m = merchantDao.findById(request.merchantId()).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        BigDecimal pct = m.getFeeRate().multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal qr = pct.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP);
        List<MerchantDtos.RateRow> rates = List.of(
                new MerchantDtos.RateRow("二维码收款", "PERCENTAGE", qr),
                new MerchantDtos.RateRow("刷卡 / 快捷", "PERCENTAGE", pct),
                new MerchantDtos.RateRow("网银 B2B", "PERCENTAGE", pct.multiply(new BigDecimal("0.7")).setScale(2, RoundingMode.HALF_UP))
        );
        return new MerchantDtos.RateTableResponse(request.merchantId(), rates);
    }

    @Override
    public MerchantDtos.SettlementOverviewResponse settlementOverview(MerchantDtos.SettlementOverviewRequest request) {
        merchantDao.findById(request.merchantId()).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        List<MerchantDtos.SettlementLedgerRow> records = payLedger.getOrDefault(request.merchantId(), new CopyOnWriteArrayList<>());
        BigDecimal pending = records.stream()
                .filter(r -> "处理中".equals(r.status()))
                .map(MerchantDtos.SettlementLedgerRow::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal settled = records.stream()
                .filter(r -> "已结算".equals(r.status()))
                .map(MerchantDtos.SettlementLedgerRow::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MerchantDtos.SettlementOverviewResponse(
                request.merchantId(),
                pending,
                settled,
                BigDecimal.ZERO,
                records.size(),
                records.stream().limit(50).toList()
        );
    }

    @Override
    public MerchantDtos.RecordPaymentResponse recordPayment(MerchantDtos.RecordPaymentRequest request) {
        MerchantRecord record = merchantDao.findById(request.merchantId()).orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        BigDecimal fee = request.amount().multiply(record.getFeeRate()).setScale(2, RoundingMode.HALF_UP);
        MerchantDtos.SettlementLedgerRow row = new MerchantDtos.SettlementLedgerRow(
                "PAY-" + request.transactionId(),
                request.merchantId(),
                request.amount().setScale(2, RoundingMode.HALF_UP),
                fee,
                "处理中",
                LocalDateTime.now().format(TS),
                request.remark()
        );
        payLedger.computeIfAbsent(request.merchantId(), k -> new CopyOnWriteArrayList<>()).add(0, row);
        return new MerchantDtos.RecordPaymentResponse(request.merchantId(), request.transactionId(), row.amount(), fee, "已记录支付流水");
    }
}
