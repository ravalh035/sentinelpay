-- Demo accounts so the API is usable immediately after startup.
-- Users (with BCrypt-hashed passwords) are seeded by DataSeeder at boot.

INSERT INTO account
    (version, created_at, updated_at, account_number, holder_name, home_country, currency, balance, status, last_activity_at)
VALUES
    (0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ACCT1000000001', 'Asha Mehta',   'IN', 'INR', 250000.00, 'ACTIVE',  CURRENT_TIMESTAMP),
    (0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ACCT1000000002', 'Liam Carter',  'GB', 'GBP', 18000.00,  'ACTIVE',  CURRENT_TIMESTAMP),
    (0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ACCT1000000003', 'Noah Kim',     'US', 'USD', 500.00,    'DORMANT', NULL);
