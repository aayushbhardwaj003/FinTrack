-- FinTrack Seed Data for Development & Testing
USE fintrack_db;

-- -------------------------------------------------------------
-- 1. DEFAULT GLOBAL CATEGORIES (user_id IS NULL)
-- -------------------------------------------------------------
INSERT INTO categories (id, name, type, user_id, created_at) VALUES
(1, 'Salary', 'INCOME', NULL, NOW()),
(2, 'Freelance', 'INCOME', NULL, NOW()),
(3, 'Investment', 'INCOME', NULL, NOW()),
(4, 'Other Income', 'INCOME', NULL, NOW()),
(5, 'Food', 'EXPENSE', NULL, NOW()),
(6, 'Travel', 'EXPENSE', NULL, NOW()),
(7, 'Shopping', 'EXPENSE', NULL, NOW()),
(8, 'Bills', 'EXPENSE', NULL, NOW()),
(9, 'Education', 'EXPENSE', NULL, NOW()),
(10, 'Entertainment', 'EXPENSE', NULL, NOW()),
(11, 'Healthcare', 'EXPENSE', NULL, NOW()),
(12, 'Other Expense', 'EXPENSE', NULL, NOW())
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
-- Covering each month back till January 2026 to demonstrate analytics
-- -------------------------------------------------------------
INSERT INTO transactions (user_id, category_id, amount, type, description, transaction_date, created_at) VALUES
-- November 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-11-01', NOW()),
(1, 2, 22000.00, 'INCOME', 'Full-Stack Consulting Project', '2026-11-12', NOW()),
(1, 5, 5400.00, 'EXPENSE', 'Supermarket & Pantry Stockup', '2026-11-03', NOW()),
(1, 8, 6800.00, 'EXPENSE', 'Winter Electricity & High-Speed Internet', '2026-11-05', NOW()),
(1, 6, 3400.00, 'EXPENSE', 'Fuel & Highway Tolls', '2026-11-08', NOW()),
(1, 7, 9200.00, 'EXPENSE', 'Noise-Canceling Wireless Headphones', '2026-11-15', NOW()),
(1, 11, 2600.00, 'EXPENSE', 'Annual Health Checkup & Prescription', '2026-11-18', NOW()),
(1, 10, 2800.00, 'EXPENSE', 'IMAX Movie & Weekend Dinner', '2026-11-22', NOW()),
(1, 5, 1850.00, 'EXPENSE', 'Gourmet Cafe & Bakery', '2026-11-25', NOW()),

-- October 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-10-01', NOW()),
(1, 1, 35000.00, 'INCOME', 'Quarterly Performance Bonus', '2026-10-10', NOW()),
(1, 3, 6200.00, 'INCOME', 'Stock Portfolio Dividend Payout', '2026-10-18', NOW()),
(1, 5, 6800.00, 'EXPENSE', 'Diwali Festive Groceries & Sweets', '2026-10-04', NOW()),
(1, 8, 5900.00, 'EXPENSE', 'Home Utility Bills & Gas Pipeline', '2026-10-07', NOW()),
(1, 6, 8500.00, 'EXPENSE', 'Flight Tickets for Festival Visit', '2026-10-12', NOW()),
(1, 7, 14200.00, 'EXPENSE', 'Festive Ethnic Wear & Home Decor', '2026-10-16', NOW()),
(1, 5, 4100.00, 'EXPENSE', 'Family Feast & Restaurant Dining', '2026-10-21', NOW()),
(1, 10, 3200.00, 'EXPENSE', 'Standup Comedy Show & Refreshments', '2026-10-26', NOW()),

-- September 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-09-01', NOW()),
(1, 2, 18500.00, 'INCOME', 'Full-Stack Freelance Client Project', '2026-09-10', NOW()),
(1, 3, 5200.00, 'INCOME', 'Mutual Fund Dividends', '2026-09-15', NOW()),
(1, 5, 4250.00, 'EXPENSE', 'Supermarket & Weekly Grocery', '2026-09-03', NOW()),
(1, 5, 3200.00, 'EXPENSE', 'Weekend Family Dinner at Olive Bistro', '2026-09-07', NOW()),
(1, 8, 6400.00, 'EXPENSE', 'High-Speed Fiber Internet & Electricity', '2026-09-05', NOW()),
(1, 6, 3800.00, 'EXPENSE', 'Uber & Fuel expenses', '2026-09-11', NOW()),
(1, 7, 11500.00, 'EXPENSE', 'Ergonomic Desk Chair & Mechanical Keyboard', '2026-09-14', NOW()),
(1, 10, 2400.00, 'EXPENSE', 'Movie tickets & OTT Subscriptions', '2026-09-16', NOW()),
(1, 11, 1800.00, 'EXPENSE', 'Dental Checkup & Vitamins', '2026-09-18', NOW()),
(1, 5, 2100.00, 'EXPENSE', 'Organic Vegetables & Dairy Store', '2026-09-20', NOW()),

-- August 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-08-01', NOW()),
(1, 2, 12000.00, 'INCOME', 'Consulting & Code Review', '2026-08-14', NOW()),
(1, 5, 8900.00, 'EXPENSE', 'August Groceries & Dining', '2026-08-05', NOW()),
(1, 8, 5800.00, 'EXPENSE', 'August Utility Bills', '2026-08-08', NOW()),
(1, 6, 4200.00, 'EXPENSE', 'Commute & Metro Card Recharge', '2026-08-12', NOW()),
(1, 7, 8500.00, 'EXPENSE', 'Festive Season Clothing', '2026-08-20', NOW()),
(1, 10, 3100.00, 'EXPENSE', 'Concert & Dining', '2026-08-25', NOW()),

-- July 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-07-01', NOW()),
(1, 3, 4500.00, 'INCOME', 'Quarterly Interest Payout', '2026-07-10', NOW()),
(1, 5, 7800.00, 'EXPENSE', 'July Groceries', '2026-07-06', NOW()),
(1, 8, 6100.00, 'EXPENSE', 'Electricity & Water Bills', '2026-07-09', NOW()),
(1, 6, 5100.00, 'EXPENSE', 'Intercity Train Tickets', '2026-07-15', NOW()),
(1, 9, 6500.00, 'EXPENSE', 'Cloud Architecture Online Certification Course', '2026-07-22', NOW()),

-- June 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-06-01', NOW()),
(1, 2, 16000.00, 'INCOME', 'Cloud Architecture Consulting', '2026-06-15', NOW()),
(1, 5, 7200.00, 'EXPENSE', 'Summer Groceries & Fruits', '2026-06-04', NOW()),
(1, 8, 7600.00, 'EXPENSE', 'AC Servicing & Power Bill', '2026-06-06', NOW()),
(1, 6, 6800.00, 'EXPENSE', 'Weekend Getaway Resort Stay', '2026-06-10', NOW()),
(1, 7, 5400.00, 'EXPENSE', 'Summer Apparel & Swimwear', '2026-06-18', NOW()),
(1, 11, 2200.00, 'EXPENSE', 'Dermatologist Consultation & Sunscreen', '2026-06-22', NOW()),
(1, 10, 3800.00, 'EXPENSE', 'Music Festival Pass & Food Trucks', '2026-06-27', NOW()),

-- May 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-05-01', NOW()),
(1, 2, 14500.00, 'INCOME', 'Mobile App UI/UX Design Sprint', '2026-05-14', NOW()),
(1, 5, 8100.00, 'EXPENSE', 'Monthly Supermarket Groceries', '2026-05-03', NOW()),
(1, 8, 6200.00, 'EXPENSE', 'Electricity, Water & Fiber Broadband', '2026-05-08', NOW()),
(1, 6, 3900.00, 'EXPENSE', 'Commute Metro Pass & Uber Rides', '2026-05-12', NOW()),
(1, 9, 3200.00, 'EXPENSE', 'Kindle Books & Technical Guides', '2026-05-17', NOW()),
(1, 5, 2600.00, 'EXPENSE', 'Casual Dining & Cafe Meetings', '2026-05-23', NOW()),
(1, 7, 7900.00, 'EXPENSE', 'Smart Fitness Watch', '2026-05-28', NOW()),

-- April 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-04-01', NOW()),
(1, 3, 4800.00, 'INCOME', 'Q1 Mutual Fund Dividend Payout', '2026-04-10', NOW()),
(1, 5, 6900.00, 'EXPENSE', 'Weekly Fresh Groceries & Dairy', '2026-04-05', NOW()),
(1, 8, 5400.00, 'EXPENSE', 'Utility Bills & Gas Cylinder', '2026-04-09', NOW()),
(1, 6, 4600.00, 'EXPENSE', 'Intercity Cab & Expressway Tolls', '2026-04-14', NOW()),
(1, 7, 6800.00, 'EXPENSE', 'Running Shoes & Sports Apparel', '2026-04-19', NOW()),
(1, 11, 3500.00, 'EXPENSE', 'Full Body Health Screening', '2026-04-24', NOW()),
(1, 10, 2400.00, 'EXPENSE', 'Cinema Premiere & Dinner', '2026-04-27', NOW()),

-- March 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-03-01', NOW()),
(1, 2, 19000.00, 'INCOME', 'Backend API Optimization Contract', '2026-03-12', NOW()),
(1, 4, 12500.00, 'INCOME', 'Annual Tax Refund Credit', '2026-03-25', NOW()),
(1, 5, 7400.00, 'EXPENSE', 'Supermarket Supplies & Groceries', '2026-03-04', NOW()),
(1, 8, 5100.00, 'EXPENSE', 'Electricity & Water Utility Payments', '2026-03-08', NOW()),
(1, 6, 4800.00, 'EXPENSE', 'Spring Train Journey Tickets', '2026-03-15', NOW()),
(1, 7, 4500.00, 'EXPENSE', 'Home Office Lighting & Desk Accessories', '2026-03-18', NOW()),
(1, 9, 5800.00, 'EXPENSE', 'Online Kubernetes Mastery Course', '2026-03-22', NOW()),
(1, 5, 2900.00, 'EXPENSE', 'Weekend Brunch with Friends', '2026-03-29', NOW()),

-- February 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-02-01', NOW()),
(1, 2, 11000.00, 'INCOME', 'Website Migration Consulting', '2026-02-14', NOW()),
(1, 5, 6800.00, 'EXPENSE', 'February Groceries & Essentials', '2026-02-03', NOW()),
(1, 8, 5600.00, 'EXPENSE', 'Internet & Power Bills', '2026-02-07', NOW()),
(1, 6, 3600.00, 'EXPENSE', 'Cab Rides & Fuel', '2026-02-12', NOW()),
(1, 5, 4500.00, 'EXPENSE', 'Valentine Fine Dining Dinner', '2026-02-14', NOW()),
(1, 7, 8200.00, 'EXPENSE', 'Gift Watch & Perfume', '2026-02-16', NOW()),
(1, 11, 3800.00, 'EXPENSE', 'Optical Exam & Blue-Cut Eyeglasses', '2026-02-22', NOW()),

-- January 2026
(1, 1, 75000.00, 'INCOME', 'Tech Corp Monthly Salary', '2026-01-01', NOW()),
(1, 1, 25000.00, 'INCOME', 'New Year Performance Bonus', '2026-01-10', NOW()),
(1, 3, 4200.00, 'INCOME', 'Fixed Deposit Quarterly Interest', '2026-01-18', NOW()),
(1, 10, 4800.00, 'EXPENSE', 'New Year Party & Dinner Celebration', '2026-01-02', NOW()),
(1, 5, 7600.00, 'EXPENSE', 'Monthly Household Groceries', '2026-01-05', NOW()),
(1, 8, 5800.00, 'EXPENSE', 'High-Speed Internet & Electricity Bill', '2026-01-08', NOW()),
(1, 9, 12000.00, 'EXPENSE', 'Annual Gym & Fitness Membership', '2026-01-12', NOW()),
(1, 6, 3500.00, 'EXPENSE', 'Winter Commute & Metro Pass', '2026-01-15', NOW()),
(1, 7, 7500.00, 'EXPENSE', 'Winter Jacket & Thermal Wear', '2026-01-20', NOW()),
(1, 11, 1900.00, 'EXPENSE', 'Routine Health Check & Multivitamins', '2026-01-26', NOW());

-- -------------------------------------------------------------
-- 4. SAMPLE BUDGETS FOR DEMO USER (September 2026)
-- Demonstrates Normal, Warning, Critical, and Exceeded states
-- -------------------------------------------------------------
INSERT INTO budgets (user_id, category_id, amount, month, year, created_at) VALUES
-- Food: spent 9550 out of 12000 => 79.5% (WARNING state)
(1, 5, 12000.00, 9, 2026, NOW()),
-- Bills: spent 6400 out of 7000 => 91.4% (CRITICAL state)
(1, 8, 7000.00, 9, 2026, NOW()),
-- Travel: spent 3800 out of 6000 => 63.3% (NORMAL state)
(1, 6, 6000.00, 9, 2026, NOW()),
-- Shopping: spent 11500 out of 10000 => 115% (EXCEEDED state)
(1, 7, 10000.00, 9, 2026, NOW()),
-- Entertainment: spent 2400 out of 4000 => 60.0% (NORMAL state)
(1, 10, 4000.00, 9, 2026, NOW())
ON DUPLICATE KEY UPDATE amount=VALUES(amount);
