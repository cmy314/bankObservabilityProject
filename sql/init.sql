-- 用户信息表（客户主数据；卡密、绑定卡号在用户侧）
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64) NOT NULL UNIQUE COMMENT '业务用户ID',
    full_name VARCHAR(128) DEFAULT '',
    id_number VARCHAR(32) NOT NULL,
    id_type VARCHAR(32) DEFAULT NULL,
    phone VARCHAR(32) NOT NULL UNIQUE,
    address VARCHAR(255) DEFAULT NULL,
    nationality VARCHAR(64) DEFAULT NULL,
    gender VARCHAR(16) DEFAULT NULL,
    id_expiry DATE NULL,
    password VARCHAR(128) NOT NULL,
    bound_card_no VARCHAR(19) DEFAULT NULL,
    card_pin VARCHAR(32) DEFAULT NULL,
    occupation VARCHAR(64) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_users_id_number (id_number)
);

-- 账户/银行卡表：与 users 通过证件号 id_number 逻辑关联，无外键
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_number VARCHAR(32) NOT NULL,
    card_no VARCHAR(19) NOT NULL,
    balance DECIMAL(18,2) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_card_no (card_no),
    KEY idx_accounts_id_number (id_number)
);

-- 交易流水表
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_user_id BIGINT,
    to_user_id BIGINT,
    from_account_id BIGINT,
    to_account_id BIGINT,
    amount DECIMAL(18,2) NOT NULL,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255) DEFAULT '',
    merchant_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 样例：Alice 两张卡，Bob 一张卡（证件号与 users.id_number 一致）
INSERT INTO users (user_id, full_name, id_number, id_type, phone, password, bound_card_no, card_pin, address, nationality, gender, occupation) VALUES
('U_ALICE', 'Alice', 'ID110101199001011234', '身份证', '13800000001', '123456', '6222020000000001', '123456', '', '中国', '女', '工程师'),
('U_BOB', 'Bob', 'ID110101199002021234', '身份证', '13800000002', '123456', '6222020000000003', '123456', '', '中国', '男', '教师')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

INSERT INTO accounts (id_number, card_no, balance) VALUES
('ID110101199001011234', '6222020000000001', 10000.00),
('ID110101199001011234', '6222020000000002', 5000.00),
('ID110101199002021234', '6222020000000003', 8000.00)
ON DUPLICATE KEY UPDATE balance = VALUES(balance);
