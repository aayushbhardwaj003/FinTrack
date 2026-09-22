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
        Category salary = categories.get("Salary");
        Category freelance = categories.get("Freelance");
        Category investment = categories.get("Investment");

        LocalDate now = LocalDate.now();
        int curYear = now.getYear();
        int curMonth = now.getMonthValue();

        // Add Transactions for Current Month
        if (salary != null) {
            transactionRepository.save(new Transaction(demoUser, salary, BigDecimal.valueOf(75000), TransactionType.INCOME, "Monthly Tech Salary", LocalDate.of(curYear, curMonth, 1)));
        }
        if (freelance != null) {
            transactionRepository.save(new Transaction(demoUser, freelance, BigDecimal.valueOf(18500), TransactionType.INCOME, "Freelance API Development", LocalDate.of(curYear, curMonth, 8)));
        }
        if (investment != null) {
            transactionRepository.save(new Transaction(demoUser, investment, BigDecimal.valueOf(5200), TransactionType.INCOME, "Mutual Fund Dividend Payout", LocalDate.of(curYear, curMonth, 15)));
        }

        if (food != null) {
            transactionRepository.save(new Transaction(demoUser, food, BigDecimal.valueOf(4250), TransactionType.EXPENSE, "Supermarket Groceries", LocalDate.of(curYear, curMonth, 3)));
            transactionRepository.save(new Transaction(demoUser, food, BigDecimal.valueOf(3200), TransactionType.EXPENSE, "Weekend Dinner at Bistro", LocalDate.of(curYear, curMonth, 7)));
            transactionRepository.save(new Transaction(demoUser, food, BigDecimal.valueOf(2100), TransactionType.EXPENSE, "Organic Produce Store", LocalDate.of(curYear, curMonth, 14)));
        }
        if (bills != null) {
            transactionRepository.save(new Transaction(demoUser, bills, BigDecimal.valueOf(6400), TransactionType.EXPENSE, "Electricity and Fiber Internet", LocalDate.of(curYear, curMonth, 5)));
        }
        if (travel != null) {
            transactionRepository.save(new Transaction(demoUser, travel, BigDecimal.valueOf(3800), TransactionType.EXPENSE, "Fuel and Metro Card Recharge", LocalDate.of(curYear, curMonth, 11)));
        }
        if (shopping != null) {
            transactionRepository.save(new Transaction(demoUser, shopping, BigDecimal.valueOf(11500), TransactionType.EXPENSE, "Ergonomic Office Chair", LocalDate.of(curYear, curMonth, 12)));
        }
        if (entertainment != null) {
            transactionRepository.save(new Transaction(demoUser, entertainment, BigDecimal.valueOf(2400), TransactionType.EXPENSE, "Movie Tickets and Streaming Subscriptions", LocalDate.of(curYear, curMonth, 16)));
        }
        if (healthcare != null) {
            transactionRepository.save(new Transaction(demoUser, healthcare, BigDecimal.valueOf(1800), TransactionType.EXPENSE, "Dental Checkup and Vitamins", LocalDate.of(curYear, curMonth, 18)));
        }

        // Add Transactions for Previous Month
        LocalDate prevMonthDate = now.minusMonths(1);
        int prevYear = prevMonthDate.getYear();
        int prevMonth = prevMonthDate.getMonthValue();

        if (salary != null) {
            transactionRepository.save(new Transaction(demoUser, salary, BigDecimal.valueOf(75000), TransactionType.INCOME, "Monthly Tech Salary", LocalDate.of(prevYear, prevMonth, 1)));
        }
        if (freelance != null) {
            transactionRepository.save(new Transaction(demoUser, freelance, BigDecimal.valueOf(12000), TransactionType.INCOME, "Consulting & Code Review", LocalDate.of(prevYear, prevMonth, 12)));
        }
        if (food != null) {
            transactionRepository.save(new Transaction(demoUser, food, BigDecimal.valueOf(8900), TransactionType.EXPENSE, "August Groceries & Dining", LocalDate.of(prevYear, prevMonth, 5)));
        }
        if (bills != null) {
            transactionRepository.save(new Transaction(demoUser, bills, BigDecimal.valueOf(5800), TransactionType.EXPENSE, "August Utility Bills", LocalDate.of(prevYear, prevMonth, 8)));
        }
        if (travel != null) {
            transactionRepository.save(new Transaction(demoUser, travel, BigDecimal.valueOf(4200), TransactionType.EXPENSE, "Commute & Cab Rides", LocalDate.of(prevYear, prevMonth, 14)));
        }
        if (shopping != null) {
            transactionRepository.save(new Transaction(demoUser, shopping, BigDecimal.valueOf(8500), TransactionType.EXPENSE, "Apparel and Footwear", LocalDate.of(prevYear, prevMonth, 20)));
        }

        // Seed Sample Budgets for Current Month
        // Food: spent 9550 / 12000 => 79.5% (WARNING)
        if (food != null) {
            budgetRepository.save(new Budget(demoUser, food, BigDecimal.valueOf(12000), curMonth, curYear));
        }
        // Bills: spent 6400 / 7000 => 91.4% (CRITICAL)
        if (bills != null) {
            budgetRepository.save(new Budget(demoUser, bills, BigDecimal.valueOf(7000), curMonth, curYear));
        }
        // Travel: spent 3800 / 6000 => 63.3% (NORMAL)
        if (travel != null) {
            budgetRepository.save(new Budget(demoUser, travel, BigDecimal.valueOf(6000), curMonth, curYear));
        }
        // Shopping: spent 11500 / 10000 => 115% (EXCEEDED)
        if (shopping != null) {
            budgetRepository.save(new Budget(demoUser, shopping, BigDecimal.valueOf(10000), curMonth, curYear));
        }
        // Entertainment: spent 2400 / 4000 => 60.0% (NORMAL)
        if (entertainment != null) {
            budgetRepository.save(new Budget(demoUser, entertainment, BigDecimal.valueOf(4000), curMonth, curYear));
        }
    }
}
