package com.bank.loan.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 升级后若库中同时存在 {@code biz_user_id}（新）与 {@code user_id BIGINT}（旧），
 * Hibernate 插入时不会填旧列，MySQL 会报：Field 'user_id' doesn't have a default value。
 * 启动时检测到该组合则先删外键再删除遗留 {@code user_id} 列。
 */
@Component
@Order(Integer.MIN_VALUE)
public class LoanLegacySchemaCleanup implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public LoanLegacySchemaCleanup(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        cleanupTable("loan_credit_limits");
        cleanupTable("loans");
    }

    private void cleanupTable(String tableName) {
        if (!tableExists(tableName) || !columnExists(tableName, "biz_user_id") || !columnExists(tableName, "user_id")) {
            return;
        }
        dropForeignKeysOnColumn(tableName, "user_id");
        jdbcTemplate.execute("ALTER TABLE `" + tableName + "` DROP COLUMN `user_id`");
    }

    private boolean tableExists(String tableName) {
        Long n = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*) FROM information_schema.TABLES
                        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
                        """,
                Long.class,
                tableName);
        return n != null && n > 0;
    }

    private boolean columnExists(String tableName, String columnName) {
        Long n = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*) FROM information_schema.COLUMNS
                        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?
                        """,
                Long.class,
                tableName,
                columnName);
        return n != null && n > 0;
    }

    private void dropForeignKeysOnColumn(String tableName, String columnName) {
        String q = """
                SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = ?
                  AND COLUMN_NAME = ?
                  AND REFERENCED_TABLE_NAME IS NOT NULL
                """;
        List<String> names = jdbcTemplate.queryForList(q, String.class, tableName, columnName);
        for (String fk : names) {
            jdbcTemplate.execute("ALTER TABLE `" + tableName + "` DROP FOREIGN KEY `" + fk + "`");
        }
    }
}
