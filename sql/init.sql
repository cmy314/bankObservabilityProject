CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    full_name VARCHAR(128) DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    balance DECIMAL(18,2) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_user_id BIGINT,
    to_user_id BIGINT,
    amount DECIMAL(18,2) NOT NULL,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255) DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (username, password, full_name) VALUES
('alice', '123456', 'Alice')
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO users (username, password, full_name) VALUES
('bob', '123456', 'Bob')
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO accounts (user_id, balance) VALUES
(1, 10000.00)
ON DUPLICATE KEY UPDATE balance = balance;

INSERT INTO accounts (user_id, balance) VALUES
(2, 8000.00)
ON DUPLICATE KEY UPDATE balance = balance;
