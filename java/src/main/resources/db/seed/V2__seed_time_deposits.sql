-- Sample data, loaded only with the "local" profile. Ids 1..6 are assigned in insert order on a fresh database.
INSERT INTO "timeDeposits" ("planType", "openedDate", "lastInterestAppliedDate", "balance")
VALUES ('basic',   '2024-01-01', NULL, 10000.00),   -- 1: earns 1%
       ('student', '2024-03-01', NULL, 5000.00),    -- 2: earns 3%
       ('premium', '2024-01-15', NULL, 25000.00),   -- 3: earns 5%
       ('premium', '2024-06-01', NULL, 1234567.00), -- 4: earns 5% only after 45 days
       ('student', '2023-01-01', NULL, 8000.00),    -- 5: too old for student interest
       ('gold',    '2024-01-01', NULL, 7500.00);    -- 6: unknown plan, earns nothing

INSERT INTO "withdrawals" ("timeDepositId", "amount", "date")
VALUES (1, 500.00, '2024-02-10'),
       (3, 1000.00, '2024-03-05'),
       (3, 250.50, '2024-04-20');
