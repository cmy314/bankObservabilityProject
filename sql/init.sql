-- 开发环境全量重置：先删表再建表，清理历史脏数据
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS loan_credit_limits;
DROP TABLE IF EXISTS merchants;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户主数据（不含卡号、卡密等业务账户字段）
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(10) NOT NULL UNIQUE COMMENT '业务用户ID，10位数字',
    full_name VARCHAR(128) DEFAULT '',
    id_number VARCHAR(32) NOT NULL,
    id_type VARCHAR(32) DEFAULT NULL,
    phone VARCHAR(32) NOT NULL UNIQUE,
    address VARCHAR(255) DEFAULT NULL,
    nationality VARCHAR(64) DEFAULT NULL,
    gender VARCHAR(16) DEFAULT NULL,
    id_expiry DATE NULL,
    password VARCHAR(128) NOT NULL,
    occupation VARCHAR(64) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_users_id_number (id_number)
);

-- 用户授信额度（按 users.user_id 业务客户号）
CREATE TABLE loan_credit_limits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    biz_user_id VARCHAR(10) NOT NULL UNIQUE COMMENT 'users.user_id',
    credit_limit DECIMAL(18,2) NOT NULL,
    annual_rate DECIMAL(10,6) NOT NULL DEFAULT 0.072000 COMMENT '年利率，如 0.072=7.2%',
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_credit_biz_user FOREIGN KEY (biz_user_id) REFERENCES users (user_id)
);

-- 商户（收款商户主数据）
CREATE TABLE merchants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '内部主键，支付/流水 merchant_id 引用此列',
    merchant_code VARCHAR(32) NOT NULL UNIQUE COMMENT '商户业务编号',
    merchant_name VARCHAR(128) NOT NULL,
    contact_name VARCHAR(64) NOT NULL DEFAULT '',
    contact_phone VARCHAR(32) NOT NULL DEFAULT '',
    category VARCHAR(64) DEFAULT '',
    fee_rate DECIMAL(10,6) NOT NULL COMMENT '费率，如 0.006000 表示 0.6%',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 账户/银行卡：user_id 对应 users.user_id；卡密在本表
CREATE TABLE accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(10) NOT NULL COMMENT '对应 users.user_id',
    id_number VARCHAR(32) NOT NULL,
    card_no VARCHAR(19) NOT NULL,
    card_pin VARCHAR(32) NOT NULL,
    balance DECIMAL(18,2) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_card_no (card_no),
    KEY idx_accounts_id_number (id_number),
    KEY idx_accounts_biz_user (user_id)
);

-- 借据（借款合同，biz_user_id 对应 users.user_id）
CREATE TABLE loans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    biz_user_id VARCHAR(10) NOT NULL COMMENT 'users.user_id',
    principal DECIMAL(18,2) NOT NULL COMMENT '本金',
    purpose VARCHAR(255) NOT NULL DEFAULT '',
    term_months INT NOT NULL COMMENT '期数（月）',
    annual_rate DECIMAL(10,6) NOT NULL COMMENT '审批时年利率快照',
    status VARCHAR(16) NOT NULL DEFAULT 'APPROVED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_loans_biz_user (biz_user_id),
    CONSTRAINT fk_loan_biz_user FOREIGN KEY (biz_user_id) REFERENCES users (user_id)
);

-- 交易流水（仅账户维度；支付类记录 merchant_id 指向 merchants.id）
CREATE TABLE transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_account_id BIGINT,
    to_account_id BIGINT,
    amount DECIMAL(18,2) NOT NULL,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255) DEFAULT '',
    merchant_id BIGINT COMMENT 'merchants.id，非空表示支付收款商户',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_txn_merchant (merchant_id),
    KEY idx_txn_type (type),
    CONSTRAINT fk_txn_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id)
);

-- 样例：Alice 两张卡，Bob 一张卡
INSERT INTO users (user_id, full_name, id_number, id_type, phone, password, address, nationality, gender, occupation) VALUES
('1000000001', 'Alice', 'ID110101199001011234', '身份证', '13800000001', '123456', '', '中国', '女', '工程师'),
('1000000002', 'Bob', 'ID110101199002021234', '身份证', '13800000002', '123456', '', '中国', '男', '教师');

-- 演示商户（id=1000 与前端默认「商户编号」一致）
INSERT INTO merchants (id, merchant_code, merchant_name, contact_name, contact_phone, category, fee_rate) VALUES
(1000, 'M00001000', '演示便利店', '张经理', '13800138000', '零售百货', 0.006000),
(1001, 'M00001001', '演示超市', '李主管', '13900139000', '零售百货', 0.005000);

INSERT INTO accounts (user_id, id_number, card_no, card_pin, balance) VALUES
('1000000001', 'ID110101199001011234', '6222020000000001', '123456', 10000.00),
('1000000001', 'ID110101199001011234', '6222020000000002', '123456', 5000.00),
('1000000002', 'ID110101199002021234', '6222020000000003', '123456', 8000.00);

-- 演示用户授信（业务号与 accounts.user_id 一致）
INSERT INTO loan_credit_limits (biz_user_id, credit_limit, annual_rate, status) VALUES
('1000000001', 100000.00, 0.072000, 'ACTIVE'),
('1000000002', 100000.00, 0.072000, 'ACTIVE');
