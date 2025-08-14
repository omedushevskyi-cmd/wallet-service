CREATE TABLE wallets
(
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    balance DECIMAL(19, 2) NOT NULL,
    version INT            NOT NULL
);

CREATE TABLE transactions
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_id BIGINT         NOT NULL,
    amount    DECIMAL(19, 2) NOT NULL,
    type      VARCHAR(10)    NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wallet FOREIGN KEY (wallet_id) REFERENCES wallets (id)
);

CREATE INDEX idx_transactions_wallet_id ON transactions (wallet_id);