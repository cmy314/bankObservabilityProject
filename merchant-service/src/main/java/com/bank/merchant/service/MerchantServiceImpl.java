package com.bank.merchant.service;

import com.bank.merchant.api.MerchantDtos;
import com.bank.merchant.dao.MerchantDao;
import com.bank.merchant.model.MerchantRecord;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MerchantServiceImpl extends MerchantService {
    private final MerchantDao merchantDao;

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
        List<MerchantDtos.SettlementLedgerRow> records = List.of(
                new MerchantDtos.SettlementLedgerRow("ST-202601-001", request.merchantId(), new BigDecimal("56890.00"), new BigDecimal("341.40"), "处理中", "2026-01-15 10:30"),
                new MerchantDtos.SettlementLedgerRow("ST-202601-002", request.merchantId(), new BigDecimal("125680.00"), new BigDecimal("754.08"), "已结算", "2026-01-14 15:20"),
                new MerchantDtos.SettlementLedgerRow("ST-202601-003", request.merchantId(), new BigDecimal("89200.00"), new BigDecimal("535.20"), "已结算", "2026-01-13 09:10")
        );
        return new MerchantDtos.SettlementOverviewResponse(
                request.merchantId(),
                new BigDecimal("568920.00"),
                new BigDecimal("2856320.00"),
                new BigDecimal("125680.00"),
                156L,
                records
        );
    }
}
