package com.fintrack.config;

import com.fintrack.entity.*;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            BudgetRepository budgetRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Initializing FinTrack default data...");
        Map<String, Category> categories = initDefaultCategories();
        initDemoUser(categories);
        logger.info("FinTrack data initialization completed.");
    }

    private Map<String, Category> initDefaultCategories() {
        Map<String, Category> categoryMap = new HashMap<>();

        // Default Income Categories
        String[] incomeCats = {"Salary", "Freelance", "Investment", "Other Income"};
        for (String name : incomeCats) {
            if (!categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIsNull(name, CategoryType.INCOME)) {
                Category cat = categoryRepository.save(new Category(name, CategoryType.INCOME, null));
                categoryMap.put(name, cat);
            } else {
                categoryRepository.findAllAvailableForUserAndType(0L, CategoryType.INCOME).stream()
                        .filter(c -> c.isDefault() && c.getName().equalsIgnoreCase(name))
                        .findFirst()
                        .ifPresent(c -> categoryMap.put(name, c));
            }
        }

        // Default Expense Categories
        String[] expenseCats = {
                "Food", "Travel", "Shopping", "Bills",
                "Education", "Entertainment", "Healthcare", "Other Expense"
        };
        for (String name : expenseCats) {
            if (!categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIsNull(name, CategoryType.EXPENSE)) {
                Category cat = categoryRepository.save(new Category(name, CategoryType.EXPENSE, null));
                categoryMap.put(name, cat);
            } else {
                categoryRepository.findAllAvailableForUserAndType(0L, CategoryType.EXPENSE).stream()
                        .filter(c -> c.isDefault() && c.getName().equalsIgnoreCase(name))
                        .findFirst()
                        .ifPresent(c -> categoryMap.put(name, c));
            }
        }

        return categoryMap;
    }

    private void initDemoUser(Map<String, Category> categories) {
        String demoEmail = "demo@fintrack.com";
        if (userRepository.existsByEmail(demoEmail)) {
            return;
        }

        logger.info("Seeding demo user: {} / Demo@1234", demoEmail);
        User demoUser = new User();
        demoUser.setName("Demo User");
        demoUser.setEmail(demoEmail);
        demoUser.setPassword(passwordEncoder.encode("Demo@1234"));
        demoUser = userRepository.save(demoUser);

        Category food = categories.get("Food");
        Category travel = categories.get("Travel");
        Category shopping = categories.get("Shopping");
        Category bills = categories.get("Bills");
        Category entertainment = categories.get("Entertainment");
        Category healthcare = categories.get("Healthcare");
        Category education = categories.get("Education");
        Category otherExpense = categories.get("Other Expense");
        Category salary = categories.get("Salary");
        Category freelance = categories.get("Freelance");
        Category investment = categories.get("Investment");
        Category otherIncome = categories.get("Other Income");

        // Seed comprehensive demo transactions for each month back till January 2026

        // November 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 11, 1);
        addTx(demoUser, freelance, 22000, TransactionType.INCOME, "Full-Stack Consulting Project", 2026, 11, 12);
        addTx(demoUser, food, 5400, TransactionType.EXPENSE, "Supermarket & Pantry Stockup", 2026, 11, 3);
        addTx(demoUser, bills, 6800, TransactionType.EXPENSE, "Winter Electricity & High-Speed Internet", 2026, 11, 5);
        addTx(demoUser, travel, 3400, TransactionType.EXPENSE, "Fuel & Highway Tolls", 2026, 11, 8);
        addTx(demoUser, shopping, 9200, TransactionType.EXPENSE, "Noise-Canceling Wireless Headphones", 2026, 11, 15);
        addTx(demoUser, healthcare, 2600, TransactionType.EXPENSE, "Annual Health Checkup & Prescription", 2026, 11, 18);
        addTx(demoUser, entertainment, 2800, TransactionType.EXPENSE, "IMAX Movie & Weekend Dinner", 2026, 11, 22);
        addTx(demoUser, food, 1850, TransactionType.EXPENSE, "Gourmet Cafe & Bakery", 2026, 11, 25);

        // October 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 10, 1);
        addTx(demoUser, salary, 35000, TransactionType.INCOME, "Quarterly Performance Bonus", 2026, 10, 10);
        addTx(demoUser, investment, 6200, TransactionType.INCOME, "Stock Portfolio Dividend Payout", 2026, 10, 18);
        addTx(demoUser, food, 6800, TransactionType.EXPENSE, "Diwali Festive Groceries & Sweets", 2026, 10, 4);
        addTx(demoUser, bills, 5900, TransactionType.EXPENSE, "Home Utility Bills & Gas Pipeline", 2026, 10, 7);
        addTx(demoUser, travel, 8500, TransactionType.EXPENSE, "Flight Tickets for Festival Visit", 2026, 10, 12);
        addTx(demoUser, shopping, 14200, TransactionType.EXPENSE, "Festive Ethnic Wear & Home Decor", 2026, 10, 16);
        addTx(demoUser, food, 4100, TransactionType.EXPENSE, "Family Feast & Restaurant Dining", 2026, 10, 21);
        addTx(demoUser, entertainment, 3200, TransactionType.EXPENSE, "Standup Comedy Show & Refreshments", 2026, 10, 26);

        // September 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 9, 1);
        addTx(demoUser, freelance, 18500, TransactionType.INCOME, "Full-Stack Freelance Client Project", 2026, 9, 10);
        addTx(demoUser, investment, 5200, TransactionType.INCOME, "Mutual Fund Dividends", 2026, 9, 15);
        addTx(demoUser, food, 4250, TransactionType.EXPENSE, "Supermarket & Weekly Grocery", 2026, 9, 3);
        addTx(demoUser, food, 3200, TransactionType.EXPENSE, "Weekend Family Dinner at Olive Bistro", 2026, 9, 7);
        addTx(demoUser, bills, 6400, TransactionType.EXPENSE, "High-Speed Fiber Internet & Electricity", 2026, 9, 5);
        addTx(demoUser, travel, 3800, TransactionType.EXPENSE, "Uber & Fuel expenses", 2026, 9, 11);
        addTx(demoUser, shopping, 11500, TransactionType.EXPENSE, "Ergonomic Desk Chair & Mechanical Keyboard", 2026, 9, 14);
        addTx(demoUser, entertainment, 2400, TransactionType.EXPENSE, "Movie tickets & OTT Subscriptions", 2026, 9, 16);
        addTx(demoUser, healthcare, 1800, TransactionType.EXPENSE, "Dental Checkup & Vitamins", 2026, 9, 18);
        addTx(demoUser, food, 2100, TransactionType.EXPENSE, "Organic Vegetables & Dairy Store", 2026, 9, 20);

        // August 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 8, 1);
        addTx(demoUser, freelance, 12000, TransactionType.INCOME, "Consulting & Code Review", 2026, 8, 14);
        addTx(demoUser, food, 8900, TransactionType.EXPENSE, "August Groceries & Dining", 2026, 8, 5);
        addTx(demoUser, bills, 5800, TransactionType.EXPENSE, "August Utility Bills", 2026, 8, 8);
        addTx(demoUser, travel, 4200, TransactionType.EXPENSE, "Commute & Metro Card Recharge", 2026, 8, 12);
        addTx(demoUser, shopping, 8500, TransactionType.EXPENSE, "Festive Season Clothing", 2026, 8, 20);
        addTx(demoUser, entertainment, 3100, TransactionType.EXPENSE, "Concert & Dining", 2026, 8, 25);

        // July 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 7, 1);
        addTx(demoUser, investment, 4500, TransactionType.INCOME, "Quarterly Interest Payout", 2026, 7, 10);
        addTx(demoUser, food, 7800, TransactionType.EXPENSE, "July Groceries", 2026, 7, 6);
        addTx(demoUser, bills, 6100, TransactionType.EXPENSE, "Electricity & Water Bills", 2026, 7, 9);
        addTx(demoUser, travel, 5100, TransactionType.EXPENSE, "Intercity Train Tickets", 2026, 7, 15);
        addTx(demoUser, education, 6500, TransactionType.EXPENSE, "Cloud Architecture Online Certification Course", 2026, 7, 22);

        // June 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 6, 1);
        addTx(demoUser, freelance, 16000, TransactionType.INCOME, "Cloud Architecture Consulting", 2026, 6, 15);
        addTx(demoUser, food, 7200, TransactionType.EXPENSE, "Summer Groceries & Fruits", 2026, 6, 4);
        addTx(demoUser, bills, 7600, TransactionType.EXPENSE, "AC Servicing & Power Bill", 2026, 6, 6);
        addTx(demoUser, travel, 6800, TransactionType.EXPENSE, "Weekend Getaway Resort Stay", 2026, 6, 10);
        addTx(demoUser, shopping, 5400, TransactionType.EXPENSE, "Summer Apparel & Swimwear", 2026, 6, 18);
        addTx(demoUser, healthcare, 2200, TransactionType.EXPENSE, "Dermatologist Consultation & Sunscreen", 2026, 6, 22);
        addTx(demoUser, entertainment, 3800, TransactionType.EXPENSE, "Music Festival Pass & Food Trucks", 2026, 6, 27);

        // May 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 5, 1);
        addTx(demoUser, freelance, 14500, TransactionType.INCOME, "Mobile App UI/UX Design Sprint", 2026, 5, 14);
        addTx(demoUser, food, 8100, TransactionType.EXPENSE, "Monthly Supermarket Groceries", 2026, 5, 3);
        addTx(demoUser, bills, 6200, TransactionType.EXPENSE, "Electricity, Water & Fiber Broadband", 2026, 5, 8);
        addTx(demoUser, travel, 3900, TransactionType.EXPENSE, "Commute Metro Pass & Uber Rides", 2026, 5, 12);
        addTx(demoUser, education, 3200, TransactionType.EXPENSE, "Kindle Books & Technical Guides", 2026, 5, 17);
        addTx(demoUser, food, 2600, TransactionType.EXPENSE, "Casual Dining & Cafe Meetings", 2026, 5, 23);
        addTx(demoUser, shopping, 7900, TransactionType.EXPENSE, "Smart Fitness Watch", 2026, 5, 28);

        // April 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 4, 1);
        addTx(demoUser, investment, 4800, TransactionType.INCOME, "Q1 Mutual Fund Dividend Payout", 2026, 4, 10);
        addTx(demoUser, food, 6900, TransactionType.EXPENSE, "Weekly Fresh Groceries & Dairy", 2026, 4, 5);
        addTx(demoUser, bills, 5400, TransactionType.EXPENSE, "Utility Bills & Gas Cylinder", 2026, 4, 9);
        addTx(demoUser, travel, 4600, TransactionType.EXPENSE, "Intercity Cab & Expressway Tolls", 2026, 4, 14);
        addTx(demoUser, shopping, 6800, TransactionType.EXPENSE, "Running Shoes & Sports Apparel", 2026, 4, 19);
        addTx(demoUser, healthcare, 3500, TransactionType.EXPENSE, "Full Body Health Screening", 2026, 4, 24);
        addTx(demoUser, entertainment, 2400, TransactionType.EXPENSE, "Cinema Premiere & Dinner", 2026, 4, 27);

        // March 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 3, 1);
        addTx(demoUser, freelance, 19000, TransactionType.INCOME, "Backend API Optimization Contract", 2026, 3, 12);
        addTx(demoUser, otherIncome, 12500, TransactionType.INCOME, "Annual Tax Refund Credit", 2026, 3, 25);
        addTx(demoUser, food, 7400, TransactionType.EXPENSE, "Supermarket Supplies & Groceries", 2026, 3, 4);
        addTx(demoUser, bills, 5100, TransactionType.EXPENSE, "Electricity & Water Utility Payments", 2026, 3, 8);
        addTx(demoUser, travel, 4800, TransactionType.EXPENSE, "Spring Train Journey Tickets", 2026, 3, 15);
        addTx(demoUser, shopping, 4500, TransactionType.EXPENSE, "Home Office Lighting & Desk Accessories", 2026, 3, 18);
        addTx(demoUser, education, 5800, TransactionType.EXPENSE, "Online Kubernetes Mastery Course", 2026, 3, 22);
        addTx(demoUser, food, 2900, TransactionType.EXPENSE, "Weekend Brunch with Friends", 2026, 3, 29);

        // February 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 2, 1);
        addTx(demoUser, freelance, 11000, TransactionType.INCOME, "Website Migration Consulting", 2026, 2, 14);
        addTx(demoUser, food, 6800, TransactionType.EXPENSE, "February Groceries & Essentials", 2026, 2, 3);
        addTx(demoUser, bills, 5600, TransactionType.EXPENSE, "Internet & Power Bills", 2026, 2, 7);
        addTx(demoUser, travel, 3600, TransactionType.EXPENSE, "Cab Rides & Fuel", 2026, 2, 12);
        addTx(demoUser, food, 4500, TransactionType.EXPENSE, "Valentine Fine Dining Dinner", 2026, 2, 14);
        addTx(demoUser, shopping, 8200, TransactionType.EXPENSE, "Gift Watch & Perfume", 2026, 2, 16);
        addTx(demoUser, healthcare, 3800, TransactionType.EXPENSE, "Optical Exam & Blue-Cut Eyeglasses", 2026, 2, 22);

        // January 2026
        addTx(demoUser, salary, 75000, TransactionType.INCOME, "Tech Corp Monthly Salary", 2026, 1, 1);
        addTx(demoUser, salary, 25000, TransactionType.INCOME, "New Year Performance Bonus", 2026, 1, 10);
        addTx(demoUser, investment, 4200, TransactionType.INCOME, "Fixed Deposit Quarterly Interest", 2026, 1, 18);
        addTx(demoUser, entertainment, 4800, TransactionType.EXPENSE, "New Year Party & Dinner Celebration", 2026, 1, 2);
        addTx(demoUser, food, 7600, TransactionType.EXPENSE, "Monthly Household Groceries", 2026, 1, 5);
        addTx(demoUser, bills, 5800, TransactionType.EXPENSE, "High-Speed Internet & Electricity Bill", 2026, 1, 8);
        addTx(demoUser, education, 12000, TransactionType.EXPENSE, "Annual Gym & Fitness Membership", 2026, 1, 12);
        addTx(demoUser, travel, 3500, TransactionType.EXPENSE, "Winter Commute & Metro Pass", 2026, 1, 15);
        addTx(demoUser, shopping, 7500, TransactionType.EXPENSE, "Winter Jacket & Thermal Wear", 2026, 1, 20);
        addTx(demoUser, healthcare, 1900, TransactionType.EXPENSE, "Routine Health Check & Multivitamins", 2026, 1, 26);

        // Seed Sample Budgets for September 2026 (baseline period)
        if (food != null) {
            budgetRepository.save(new Budget(demoUser, food, BigDecimal.valueOf(12000), 9, 2026));
        }
        if (bills != null) {
            budgetRepository.save(new Budget(demoUser, bills, BigDecimal.valueOf(7000), 9, 2026));
        }
        if (travel != null) {
            budgetRepository.save(new Budget(demoUser, travel, BigDecimal.valueOf(6000), 9, 2026));
        }
        if (shopping != null) {
            budgetRepository.save(new Budget(demoUser, shopping, BigDecimal.valueOf(10000), 9, 2026));
        }
        if (entertainment != null) {
            budgetRepository.save(new Budget(demoUser, entertainment, BigDecimal.valueOf(4000), 9, 2026));
        }
    }

    private void addTx(User user, Category category, double amount, TransactionType type, String desc, int year, int month, int day) {
        if (category != null) {
            transactionRepository.save(new Transaction(user, category, BigDecimal.valueOf(amount), type, desc, LocalDate.of(year, month, day)));
        }
    }
}
