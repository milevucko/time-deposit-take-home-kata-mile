--liquibase formatted sql

-- Table and column names follow the README. They are unquoted, so PostgreSQL folds them to lower case
-- and they can be used unquoted (and case-insensitively) everywhere.
-- Assumption: money is stored with 2 decimals, matching the interest, which is rounded to cents.

--changeset mile:001-create-time-deposit-tables
CREATE TABLE timeDeposits (
    id       INTEGER        PRIMARY KEY,
    planType VARCHAR(50)    NOT NULL,
    days     INTEGER        NOT NULL,
    balance  NUMERIC(19, 2) NOT NULL
);

CREATE TABLE withdrawals (
    id            INTEGER        PRIMARY KEY,
    timeDepositId INTEGER        NOT NULL REFERENCES timeDeposits (id),
    amount        NUMERIC(19, 2) NOT NULL,
    date          DATE           NOT NULL
);

-- Withdrawals are always read by deposit.
CREATE INDEX withdrawals_timeDepositId_idx ON withdrawals (timeDepositId);
