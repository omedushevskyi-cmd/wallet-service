-- add new wallets
INSERT INTO wallets (id, balance, version)
VALUES (101, 5000.00, 0);

INSERT INTO wallets (id, balance, version)
VALUES (102, 2500.00, 0);

INSERT INTO wallets (id, balance, version)
VALUES (103, 100.00, 0);

-- add test transactions for first wallet
INSERT INTO transactions (wallet_id, amount, type, timestamp)
VALUES (101, 1000.00, 'DEPOSIT', '2025-08-14 10:00:00');

INSERT INTO transactions (wallet_id, amount, type, timestamp)
VALUES (101, 500.00, 'DEPOSIT', '2025-08-14 10:05:00');

-- add test transactions for second wallet
INSERT INTO transactions (wallet_id, amount, type, timestamp)
VALUES (102, 2500.00, 'DEPOSIT', '2025-08-14 10:10:00');