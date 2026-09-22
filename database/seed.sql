-- FinTrack Seed Data for Development & Testing
USE fintrack_db;

-- -------------------------------------------------------------
-- 1. DEFAULT GLOBAL CATEGORIES (user_id IS NULL)
-- -------------------------------------------------------------
INSERT INTO categories (id, name, type, user_id) VALUES
(1, 'Salary', 'INCOME', NULL),
(2, 'Freelance', 'INCOME', NULL),
(3, 'Investment', 'INCOME', NULL),
(4, 'Other Income', 'INCOME', NULL),
(5, 'Food', 'EXPENSE', NULL),
(6, 'Travel', 'EXPENSE', NULL),
(7, 'Shopping', 'EXPENSE', NULL),
(8, 'Bills', 'EXPENSE', NULL),
(9, 'Education', 'EXPENSE', NULL),
(10, 'Entertainment', 'EXPENSE', NULL),
(11, 'Healthcare', 'EXPENSE', NULL),
(12, 'Other Expense', 'EXPENSE', NULL)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- -------------------------------------------------------------
-- 2. DEMO USER
-- Credentials: demo@fintrack.com / Demo@1234
-- Password hash: BCrypt for Demo@1234 ($2a$10$wK1E0rDq6/vHsmk4F7vKLeJg3rG.zT9fO56lTq5rE4R9h0/Y2P1qK)
-- -------------------------------------------------------------
INSERT INTO users (id, name, email, password, created_at) VALUES
(1, 'Demo User', 'demo@fintrack.com', '$2a$10$sC49uK2n30v7x5wE9b4qaeZpM7/bUq5jG34z8sR1wD2t4l5g0m1vC', NOW())
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- -------------------------------------------------------------
-- 3. SAMPLE TRANSACTIONS FOR DEMO USER
-- Covering current & recent months to demonstrate analytics
-- -------------------------------------------------------------
INSERT INTO transactions (user_id, category_id, amount, type, description, transaction_date) VALUES
-- September 2026 (Current Month)
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-09-01'),
(1, 2, 18500.00, 'INCOME', 'Full-Stack Freelance Client Project', '2026-09-10'),
(1, 3, 5200.00, 'INCOME', 'Mutual Fund Dividends', '2026-09-15'),
(1, 5, 4250.00, 'EXPENSE', 'Supermarket & Weekly Grocery', '2026-09-03'),
(1, 5, 3200.00, 'EXPENSE', 'Weekend Family Dinner at Olive Bistro', '2026-09-07'),
(1, 8, 6400.00, 'EXPENSE', 'High-Speed Fiber Internet & Electricity', '2026-09-05'),
(1, 6, 3800.00, 'EXPENSE', 'Uber & Fuel expenses', '2026-09-11'),
(1, 7, 11500.00, 'EXPENSE', 'Ergonomic Desk Chair & Mechanical Keyboard', '2026-09-14'),
(1, 10, 2400.00, 'EXPENSE', 'Movie tickets & OTT Subscriptions', '2026-09-16'),
(1, 11, 1800.00, 'EXPENSE', 'Dental Checkup & Vitamins', '2026-09-18'),
(1, 5, 2100.00, 'EXPENSE', 'Organic Vegetables & Dairy Store', '2026-09-20'),

-- August 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-08-01'),
(1, 2, 12000.00, 'INCOME', 'Consulting & Code Review', '2026-08-14'),
(1, 5, 8900.00, 'EXPENSE', 'August Groceries & Dining', '2026-08-05'),
(1, 8, 5800.00, 'EXPENSE', 'August Utility Bills', '2026-08-08'),
(1, 6, 4200.00, 'EXPENSE', 'Commute & Metro Card Recharge', '2026-08-12'),
(1, 7, 8500.00, 'EXPENSE', 'Festive Season Clothing', '2026-08-20'),
(1, 10, 3100.00, 'EXPENSE', 'Concert & Dining', '2026-08-25'),

-- July 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-07-01'),
(1, 3, 4500.00, 'INCOME', 'Quarterly Interest Payout', '2026-07-10'),
(1, 5, 7800.00, 'EXPENSE', 'July Groceries', '2026-07-06'),
(1, 8, 6100.00, 'EXPENSE', 'Electricity & Water Bills', '2026-07-09'),
(1, 6, 5100.00, 'EXPENSE', 'Intercity Train Tickets', '2026-07-15'),
(1, 9, 6500.00, 'EXPENSE', 'Cloud Architecture Online Certification Course', '2026-07-22');

-- -------------------------------------------------------------
-- 4. SAMPLE BUDGETS FOR DEMO USER (September 2026)
-- Demonstrates Normal, Warning, Critical, and Exceeded states
-- -------------------------------------------------------------
INSERT INTO budgets (user_id, category_id, amount, month, year) VALUES
-- Food: spent 9550 out of 12000 => 79.5% (WARNING state)
(1, 5, 12000.00, 9, 2026),
-- Bills: spent 6400 out of 7000 => 91.4% (CRITICAL state)
(1, 8, 7000.00, 9, 2026),
-- Travel: spent 3800 out of 6000 => 63.3% (NORMAL state)
(1, 6, 6000.00, 9, 2026),
-- Shopping: spent 11500 out of 10000 => 115% (EXCEEDED state)
(1, 7, 10000.00, 9, 2026),
-- Entertainment: spent 2400 out of 4000 => 60.0% (NORMAL state)
(1, 10, 4000.00, 9, 2026)
ON DUPLICATE KEY UPDATE amount=VALUES(amount);
