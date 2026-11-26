--liquibase formatted sql

-- One deposit per interesting case, so a balance update in Swagger UI shows each rule.

--changeset mile:demo-data
INSERT INTO timeDeposits (id, planType, days, balance) VALUES
    (1, 'basic',   30,  1000.00), -- first 30 days: no interest
    (2, 'basic',   31,  1000.00), -- 1% / 12
    (3, 'student', 365, 1000.00), -- 3% / 12
    (4, 'student', 366, 1000.00), -- after one year: no interest
    (5, 'premium', 45,  1000.00), -- premium interest starts after 45 days
    (6, 'premium', 46,  1000.00); -- 5% / 12

INSERT INTO withdrawals (id, timeDepositId, amount, date) VALUES
    (1, 2, 100.00, '2026-01-15'),
    (2, 2,  50.00, '2026-02-15'),
    (3, 6, 200.00, '2026-03-01');
