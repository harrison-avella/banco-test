DROP TABLE IF EXISTS transaction;
DROP TABLE IF EXISTS account;

CREATE TABLE account (
    id UUID DEFAULT random_uuid() PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    holder VARCHAR(100) NOT NULL,
    balance DECIMAL(15,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    active BOOLEAN NOT NULL
);

CREATE TABLE transaction (
    id UUID DEFAULT random_uuid() PRIMARY KEY,
    account_id UUID NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    previous_balance DECIMAL(15,2) NOT NULL,
    new_balance DECIMAL(15,2) NOT NULL,
    occurred_at TIMESTAMP NOT NULL,
    FOREIGN KEY (account_id) REFERENCES account(id)
);
