package com.bank.merchant.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 演示环境保证存在 id=1000/1001 等商户，避免仅 JPA 建表而从未执行 init.sql 时费率/支付页面不可用。
 */
@Component
@Order(100)
public class MerchantDemoSeed implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public MerchantDemoSeed(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        upsert(
                1000L,
                "M00001000",
                "演示便利店",
                "张经理",
                "13800138000",
                "零售百货",
                "0.006000");
        upsert(
                1001L,
                "M00001001",
                "演示超市",
                "李主管",
                "13900139000",
                "零售百货",
                "0.005000");
    }

    private void upsert(
            long id,
            String code,
            String name,
            String contact,
            String phone,
            String category,
            String feeRate) {
        jdbcTemplate.update(
                """
                        INSERT INTO merchants (id, merchant_code, merchant_name, contact_name, contact_phone, category, fee_rate)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE
                          merchant_name = VALUES(merchant_name),
                          contact_name = VALUES(contact_name),
                          contact_phone = VALUES(contact_phone),
                          category = VALUES(category),
                          fee_rate = VALUES(fee_rate)
                        """,
                id,
                code,
                name,
                contact,
                phone,
                category,
                feeRate);
    }
}
