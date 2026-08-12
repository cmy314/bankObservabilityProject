package com.bank.merchant.service;

import com.bank.merchant.api.MerchantDtos;
import com.bank.merchant.domain.MerchantEntity;
import com.bank.merchant.repo.MerchantRepository;
import com.bank.merchant.workload.WorkloadInjector;
import com.bank.merchant.workload.WorkloadProfile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class MerchantServiceImpl extends MerchantService {
    private static final String PAY = "PAY";
    private static final String SUCCESS = "SUCCESS";
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MerchantRepository merchantRepository;
    private final JdbcTemplate jdbcTemplate;
    private final WorkloadInjector workloadInjector;

    public MerchantServiceImpl(
            MerchantRepository merchantRepository,
            JdbcTemplate jdbcTemplate,
            WorkloadInjector workloadInjector) {
        this.merchantRepository = merchantRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.workloadInjector = workloadInjector;
    }

    @Override
    @Transactional
    public MerchantDtos.OnboardResponse onboard(MerchantDtos.OnboardRequest request) {
        workloadInjector.apply(WorkloadProfile.MCH_ONBOARD);
        MerchantEntity entity = new MerchantEntity();
        entity.setMerchantCode(newMerchantCode());
        entity.setMerchantName(request.merchantName());
        entity.setCategory(request.category() != null ? request.category() : "");
        entity.setContactName(request.contact());
        entity.setContactPhone(request.phone());
        entity.setFeeRate(new BigDecimal("0.006"));
        MerchantEntity saved = merchantRepository.save(entity);
        return new MerchantDtos.OnboardResponse(
                saved.getId(),
                saved.getMerchantCode(),
                saved.getMerchantName(),
                "ONBOARDED",
                saved.getCategory(),
                saved.getContactName(),
                saved.getContactPhone()
        );
    }

    @Override
    @Transactional
    public MerchantDtos.RateConfigResponse rateConfig(MerchantDtos.RateConfigRequest request) {
        workloadInjector.apply(WorkloadProfile.MCH_RATE);
        MerchantEntity entity = resolveMerchant(request.merchantId());
        entity.setFeeRate(request.feeRate());
        merchantRepository.save(entity);
        return new MerchantDtos.RateConfigResponse(entity.getId(), entity.getFeeRate(), "费率更新成功");
    }

    @Override
    public MerchantDtos.SettlementResponse settlement(MerchantDtos.SettlementRequest request) {
        workloadInjector.apply(WorkloadProfile.MCH_SETTLEMENT);
        MerchantEntity entity = resolveMerchant(request.merchantId());
        BigDecimal fee = request.amount().multiply(entity.getFeeRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal settleAmount = request.amount().subtract(fee);
        return new MerchantDtos.SettlementResponse(entity.getId(), settleAmount, "T+1", "SETTLING", fee);
    }

    @Override
    public MerchantDtos.MerchantListResponse merchantList() {
        workloadInjector.apply(WorkloadProfile.MCH_LIST);
        List<MerchantDtos.MerchantRow> rows = merchantRepository.findAll().stream()
                .map(item -> new MerchantDtos.MerchantRow(
                        item.getId(),
                        item.getMerchantCode(),
                        item.getMerchantName(),
                        item.getCategory(),
                        item.getFeeRate(),
                        "ACTIVE",
                        item.getContactName(),
                        item.getContactPhone()
                ))
                .toList();
        return new MerchantDtos.MerchantListResponse(rows);
    }

    @Override
    public MerchantDtos.RateTableResponse rateTable(MerchantDtos.RateTableRequest request) {
        workloadInjector.apply(WorkloadProfile.MCH_RATE);
        MerchantEntity m = resolveMerchant(request.merchantId());
        BigDecimal pct = m.getFeeRate().multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal qr = pct.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP);
        List<MerchantDtos.RateRow> rates = List.of(
                new MerchantDtos.RateRow("二维码收款", "PERCENTAGE", qr),
                new MerchantDtos.RateRow("刷卡 / 快捷", "PERCENTAGE", pct),
                new MerchantDtos.RateRow("网银 B2B", "PERCENTAGE", pct.multiply(new BigDecimal("0.7")).setScale(2, RoundingMode.HALF_UP))
        );
        return new MerchantDtos.RateTableResponse(m.getId(), rates);
    }

    @Override
    public MerchantDtos.SettlementOverviewResponse settlementOverview(MerchantDtos.SettlementOverviewRequest request) {
        workloadInjector.apply(WorkloadProfile.MCH_SETTLE_AGG);
        MerchantEntity merchant = resolveMerchant(request.merchantId());
        long internalId = merchant.getId();
        BigDecimal feeRate = merchant.getFeeRate();

        String sumSql = """
                SELECT COALESCE(SUM(amount - ROUND(amount * ?, 2)), 0) AS net, COUNT(*) AS cnt
                FROM transactions
                WHERE merchant_id = ? AND type = ? AND status = ?
                """;
        NetAndCount agg = jdbcTemplate.query(sumSql, rs -> {
            if (!rs.next()) {
                return new NetAndCount(BigDecimal.ZERO, 0L);
            }
            return new NetAndCount(rs.getBigDecimal("net"), rs.getLong("cnt"));
        }, feeRate, internalId, PAY, SUCCESS);
        BigDecimal pendingNet = agg.net();
        long totalCount = agg.count;

        String listSql = """
                SELECT id, amount, remark, created_at
                FROM transactions
                WHERE merchant_id = ? AND type = ? AND status = ?
                ORDER BY id DESC
                LIMIT 200
                """;
        List<MerchantDtos.SettlementLedgerRow> records = jdbcTemplate.query(listSql, (rs, rowNum) ->
                mapLedgerRow(rs, internalId, feeRate), internalId, PAY, SUCCESS);

        List<MerchantDtos.SettlementLedgerRow> limited = records.stream().limit(50).toList();

        return new MerchantDtos.SettlementOverviewResponse(
                internalId,
                pendingNet,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                totalCount,
                limited
        );
    }

    private MerchantDtos.SettlementLedgerRow mapLedgerRow(ResultSet rs, Long merchantId, BigDecimal feeRate) throws SQLException {
        long tid = rs.getLong("id");
        BigDecimal amount = rs.getBigDecimal("amount");
        LocalDateTime created = rs.getTimestamp("created_at").toLocalDateTime();
        String remark = rs.getString("remark");
        BigDecimal fee = amount.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        return new MerchantDtos.SettlementLedgerRow(
                "TXN-" + tid,
                merchantId,
                amount.setScale(2, RoundingMode.HALF_UP),
                fee,
                "待结算",
                created.format(TS),
                remark != null ? remark : ""
        );
    }

    @Override
    public MerchantDtos.RecordPaymentResponse recordPayment(MerchantDtos.RecordPaymentRequest request) {
        workloadInjector.apply(WorkloadProfile.MCH_RECORD_PAY);
        MerchantEntity merchant = merchantRepository.findById(request.merchantId())
                .orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        BigDecimal fee = request.amount().multiply(merchant.getFeeRate()).setScale(2, RoundingMode.HALF_UP);
        return new MerchantDtos.RecordPaymentResponse(
                request.merchantId(),
                request.transactionId(),
                request.amount().setScale(2, RoundingMode.HALF_UP),
                fee,
                "已同步费率试算（清算以交易流水为准）");
    }

    private MerchantEntity resolveMerchant(String merchantRef) {
        if (merchantRef == null) {
            throw new IllegalArgumentException("商户标识不能为空");
        }
        String s = merchantRef.trim();
        if (s.isEmpty()) {
            throw new IllegalArgumentException("商户标识不能为空");
        }
        if (s.chars().allMatch(Character::isDigit)) {
            try {
                long id = Long.parseLong(s);
                if (id < 1) {
                    throw new IllegalArgumentException("商户不存在");
                }
                return merchantRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("商户不存在"));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("商户不存在");
            }
        }
        return merchantRepository.findByMerchantCode(s)
                .or(() -> merchantRepository.findByMerchantCodeIgnoreCase(s))
                .orElseThrow(() -> new IllegalArgumentException("商户不存在"));
    }

    private String newMerchantCode() {
        for (int i = 0; i < 8; i++) {
            String code = "M" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
            if (!merchantRepository.existsByMerchantCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("无法生成唯一商户编号");
    }

    private record NetAndCount(BigDecimal net, long count) {}
}
