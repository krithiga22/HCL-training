
-- =============================================
-- DAY 21: BANK TRANSFER LAB
-- Transactions, COMMIT, ROLLBACK, Lost Updates
-- =============================================

CREATE DATABASE IF NOT EXISTS day21_bank_lab;
USE day21_bank_lab;


CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    account_name VARCHAR(50) NOT NULL,
    balance DECIMAL(10,2) NOT NULL
        CHECK (balance >= 0)
) ENGINE = InnoDB;

-- Insert sample accounts
INSERT INTO accounts VALUES
(1, 'Arun', 5000.00),
(2, 'Bala', 3000.00);

-- Display initial balances
SELECT * FROM accounts;

-- Successful bank transfer using COMMIT

START TRANSACTION;
UPDATE accounts
SET balance = balance - 1000
WHERE account_id = 1;
UPDATE accounts
SET balance = balance + 1000
WHERE account_id = 2;
COMMIT;

-- Verify
SELECT * FROM accounts;

-- Force a failure and use ROLLBACK

START TRANSACTION;

UPDATE accounts
SET balance = balance - 6000
WHERE account_id = 1;
ROLLBACK;

-- Verify
SELECT * FROM accounts;

-- Demonstrate the lost update
UPDATE accounts
SET balance = 5000
WHERE account_id = 1;