CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_holder VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    balance DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(20) NOT NULL,
    created_date DATE NOT NULL,
    CONSTRAINT chk_account_balance CHECK (balance >= 0),
    CONSTRAINT chk_account_type CHECK (account_type IN ('Savings', 'Current'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
    txn_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    txn_type VARCHAR(10) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    txn_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(200),
    CONSTRAINT chk_txn_type CHECK (txn_type IN ('DEBIT', 'CREDIT')),
    CONSTRAINT chk_txn_amount CHECK (amount > 0),
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB;

-- Verification queries:
SELECT * FROM accounts;
SELECT * FROM transactions;
