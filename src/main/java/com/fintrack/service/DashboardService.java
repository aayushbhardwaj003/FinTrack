package com.fintrack.service;

import com.fintrack.dto.response.CategorySpendingResponse;
import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.FinancialInsightResponse;
import com.fintrack.dto.response.MonthlyAnalyticsResponse;
import com.fintrack.entity.Budget;
import com.fintrack.entity.TransactionType;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public DashboardService(TransactionRepository transactionRepository, BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(Long userId) {
        return getSummary(userId, "THIS_MONTH");
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(Long userId, String periodStr) {
        PeriodRange periodRange = resolvePeriodRange(periodStr);

        // Overall all-time metrics
        BigDecimal allTimeIncome = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.INCOME);
        if (allTimeIncome == null) allTimeIncome = BigDecimal.ZERO;

        BigDecimal allTimeExpenses = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.EXPENSE);
        if (allTimeExpenses == null) allTimeExpenses = BigDecimal.ZERO;

        BigDecimal allTimeBalance = allTimeIncome.subtract(allTimeExpenses);

        // Selected period metrics (or all-time if ALL_TIME is selected)
        BigDecimal periodIncome;
        BigDecimal periodExpenses;

        if (periodRange.isAllTime()) {
            periodIncome = allTimeIncome;
            periodExpenses = allTimeExpenses;
        } else {
            periodIncome = transactionRepository.sumAmountByUserIdAndTypeAndDateRange(
                    userId, TransactionType.INCOME, periodRange.startDate, periodRange.endDate);
            if (periodIncome == null) periodIncome = BigDecimal.ZERO;

            periodExpenses = transactionRepository.sumAmountByUserIdAndTypeAndDateRange(
                    userId, TransactionType.EXPENSE, periodRange.startDate, periodRange.endDate);
            if (periodExpenses == null) periodExpenses = BigDecimal.ZERO;
        }

        BigDecimal periodNet = periodIncome.subtract(periodExpenses);

        // Current month metrics (for reference)
        LocalDate now = LocalDate.now();
        YearMonth currentYm = YearMonth.from(now);
        LocalDate startOfMonth = currentYm.atDay(1);
        LocalDate endOfMonth = currentYm.atEndOfMonth();

        BigDecimal currentMonthIncome = transactionRepository.sumAmountByUserIdAndTypeAndDateRange(
                userId, TransactionType.INCOME, startOfMonth, endOfMonth);
        if (currentMonthIncome == null) currentMonthIncome = BigDecimal.ZERO;

        BigDecimal currentMonthExpenses = transactionRepository.sumAmountByUserIdAndTypeAndDateRange(
                userId, TransactionType.EXPENSE, startOfMonth, endOfMonth);
        if (currentMonthExpenses == null) currentMonthExpenses = BigDecimal.ZERO;

        // Highest spending category in period (strictly period-specific - NO fallback to all-time)
        List<Object[]> categorySpending;
        if (periodRange.isAllTime()) {
            categorySpending = transactionRepository.findCategorySpendingByUserId(userId);
        } else {
            categorySpending = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                    userId, periodRange.startDate, periodRange.endDate);
        }

        String highestCategory = "None";
        BigDecimal highestAmount = BigDecimal.ZERO;

        if (!categorySpending.isEmpty()) {
            Object[] top = categorySpending.get(0);
            highestCategory = (String) top[1];
            highestAmount = (BigDecimal) top[2];
        }

        // Primary totalIncome, totalExpenses, and balance reflect the SELECTED PERIOD
        return new DashboardSummaryResponse(
                periodIncome,       // totalIncome for selected period
                periodExpenses,     // totalExpenses for selected period
                periodNet,          // balance / netBalance for selected period
                currentMonthIncome,
                currentMonthExpenses,
                periodIncome,
                periodExpenses,
                periodNet,
                periodRange.periodCode,
                periodRange.displayLabel,
                highestCategory,
                highestAmount,
                allTimeIncome,
                allTimeExpenses,
                allTimeBalance
        );
    }

    @Transactional(readOnly = true)
    public List<MonthlyAnalyticsResponse> getMonthlyAnalytics(Long userId, int pastMonths) {
        if (pastMonths <= 0) pastMonths = 6;
        if (pastMonths > 24) pastMonths = 24;

        YearMonth currentYm = YearMonth.now();
        YearMonth startYm = currentYm.minusMonths(pastMonths - 1);

        LocalDate startDate = startYm.atDay(1);
        LocalDate endDate = currentYm.atEndOfMonth();

        List<Object[]> rawData = transactionRepository.findMonthlyBreakdownByUserIdAndDateRange(
                userId, startDate, endDate);

        Map<String, Map<TransactionType, BigDecimal>> aggregationMap = new HashMap<>();

        for (Object[] row : rawData) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            TransactionType type = (TransactionType) row[2];
            BigDecimal amount = (BigDecimal) row[3];

            String key = String.format("%04d-%02d", year, month);
            aggregationMap.computeIfAbsent(key, k -> new HashMap<>()).put(type, amount);
        }

        List<MonthlyAnalyticsResponse> result = new ArrayList<>();
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("MMM yyyy");

        YearMonth iter = startYm;
        while (!iter.isAfter(currentYm)) {
            String key = iter.toString();
            Map<TransactionType, BigDecimal> typeMap = aggregationMap.getOrDefault(key, Collections.emptyMap());

            BigDecimal income = typeMap.getOrDefault(TransactionType.INCOME, BigDecimal.ZERO);
            BigDecimal expense = typeMap.getOrDefault(TransactionType.EXPENSE, BigDecimal.ZERO);
            BigDecimal netSavings = income.subtract(expense);

            result.add(new MonthlyAnalyticsResponse(
                    iter.getYear(),
                    iter.getMonthValue(),
                    iter.format(displayFormatter),
                    income,
                    expense,
                    netSavings
            ));

            iter = iter.plusMonths(1);
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<CategorySpendingResponse> getCategorySpending(Long userId, String periodStr, Integer month, Integer year) {
        List<Object[]> results;
        if (month != null && year != null) {
            YearMonth ym = YearMonth.of(year, month);
            results = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                    userId, ym.atDay(1), ym.atEndOfMonth());
        } else {
            PeriodRange range = resolvePeriodRange(periodStr);
            if (range.isAllTime()) {
                results = transactionRepository.findCategorySpendingByUserId(userId);
            } else {
                results = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                        userId, range.startDate, range.endDate);
            }
        }

        BigDecimal totalSpending = BigDecimal.ZERO;
        for (Object[] row : results) {
            totalSpending = totalSpending.add((BigDecimal) row[2]);
        }

        List<CategorySpendingResponse> responses = new ArrayList<>();
        for (Object[] row : results) {
            Long categoryId = ((Number) row[0]).longValue();
            String categoryName = (String) row[1];
            BigDecimal amount = (BigDecimal) row[2];

            double percentage = 0.0;
            if (totalSpending.compareTo(BigDecimal.ZERO) > 0) {
                percentage = amount.divide(totalSpending, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(1, RoundingMode.HALF_UP)
                        .doubleValue();
            }

            responses.add(new CategorySpendingResponse(categoryId, categoryName, amount, percentage));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<FinancialInsightResponse> getFinancialInsights(Long userId, String periodStr) {
        List<FinancialInsightResponse> insights = new ArrayList<>();
        PeriodRange periodRange = resolvePeriodRange(periodStr);

        // 1. Income vs Expense & Savings Rate
        BigDecimal income;
        BigDecimal expenses;
        if (periodRange.isAllTime()) {
            income = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.INCOME);
            expenses = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.EXPENSE);
        } else {
            income = transactionRepository.sumAmountByUserIdAndTypeAndDateRange(
                    userId, TransactionType.INCOME, periodRange.startDate, periodRange.endDate);
            expenses = transactionRepository.sumAmountByUserIdAndTypeAndDateRange(
                    userId, TransactionType.EXPENSE, periodRange.startDate, periodRange.endDate);
        }
        if (income == null) income = BigDecimal.ZERO;
        if (expenses == null) expenses = BigDecimal.ZERO;

        BigDecimal netSavings = income.subtract(expenses);

        if (income.compareTo(BigDecimal.ZERO) > 0) {
            double savingsRate = netSavings.divide(income, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();

            if (savingsRate >= 20.0) {
                insights.add(new FinancialInsightResponse(
                        "SUCCESS",
                        "Healthy Savings Rate (" + savingsRate + "%)",
                        "You saved ₹" + netSavings.setScale(0, RoundingMode.HALF_UP).toPlainString() +
                                " with a positive cash flow of " + savingsRate + "% of income for " + periodRange.displayLabel.toLowerCase() + ".",
                        "bi-piggy-bank"
                ));
            } else if (savingsRate >= 0.0) {
                insights.add(new FinancialInsightResponse(
                        "INFO",
                        "Modest Savings Rate (" + savingsRate + "%)",
                        "You saved ₹" + netSavings.setScale(0, RoundingMode.HALF_UP).toPlainString() +
                                " this period. Consider trimming top discretionary expenses to reach a 20%+ target.",
                        "bi-wallet2"
                ));
            } else {
                insights.add(new FinancialInsightResponse(
                        "ALERT",
                        "Budget Deficit Alert",
                        "Expenses exceeded income by ₹" + netSavings.abs().setScale(0, RoundingMode.HALF_UP).toPlainString() +
                                " in " + periodRange.displayLabel.toLowerCase() + ". Review non-essential spending.",
                        "bi-exclamation-octagon"
                ));
            }
        } else if (expenses.compareTo(BigDecimal.ZERO) > 0) {
            insights.add(new FinancialInsightResponse(
                    "WARNING",
                    "Expenses Without Logged Income",
                    "You have spent ₹" + expenses.setScale(0, RoundingMode.HALF_UP).toPlainString() +
                            " during " + periodRange.displayLabel.toLowerCase() + " without recording any income transactions.",
                    "bi-arrow-down-circle"
            ));
        }

        // 2. Top Expense Category & % Share
        List<Object[]> categorySpending;
        if (periodRange.isAllTime()) {
            categorySpending = transactionRepository.findCategorySpendingByUserId(userId);
        } else {
            categorySpending = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                    userId, periodRange.startDate, periodRange.endDate);
        }

        if (!categorySpending.isEmpty() && expenses.compareTo(BigDecimal.ZERO) > 0) {
            Object[] top = categorySpending.get(0);
            String topCategory = (String) top[1];
            BigDecimal topAmount = (BigDecimal) top[2];

            double share = topAmount.divide(expenses, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();

            insights.add(new FinancialInsightResponse(
                    "INFO",
                    "Top Expenditure: " + topCategory,
                    topCategory + " represents your largest expense category at " + share + "% of total spending (₹" +
                            topAmount.setScale(0, RoundingMode.HALF_UP).toPlainString() + ").",
                    "bi-pie-chart"
            ));
        }

        // 3. Active Budgets Alerts (Exceeded or Critical)
        int curMonth = LocalDate.now().getMonthValue();
        int curYear = LocalDate.now().getYear();
        List<Budget> activeBudgets = budgetRepository.findByUserIdAndMonthAndYear(userId, curMonth, curYear);

        YearMonth currentYm = YearMonth.of(curYear, curMonth);
        LocalDate curMonthStart = currentYm.atDay(1);
        LocalDate curMonthEnd = currentYm.atEndOfMonth();

        boolean anyExceeded = false;
        boolean anyWarning = false;

        for (Budget b : activeBudgets) {
            BigDecimal spent = transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(
                    userId, b.getCategory().getId(), curMonthStart, curMonthEnd);
            if (spent == null) spent = BigDecimal.ZERO;

            if (spent.compareTo(b.getAmount()) > 0) {
                BigDecimal exceededBy = spent.subtract(b.getAmount());
                insights.add(new FinancialInsightResponse(
                        "ALERT",
                        "Budget Overflow: " + b.getCategory().getName(),
                        "Monthly limit exceeded by ₹" + exceededBy.setScale(0, RoundingMode.HALF_UP).toPlainString() +
                                " (₹" + spent.setScale(0, RoundingMode.HALF_UP).toPlainString() + " spent of ₹" +
                                b.getAmount().setScale(0, RoundingMode.HALF_UP).toPlainString() + ").",
                        "bi-exclamation-triangle-fill"
                ));
                anyExceeded = true;
                break; // Show most critical exceeded alert
            } else if (b.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                double util = spent.divide(b.getAmount(), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue();
                if (util >= 75.0 && !anyWarning) {
                    insights.add(new FinancialInsightResponse(
                            "WARNING",
                            "Approaching Limit: " + b.getCategory().getName(),
                            b.getCategory().getName() + " is at " + Math.round(util) + "% of its monthly budget limit.",
                            "bi-exclamation-circle"
                    ));
                    anyWarning = true;
                }
            }
        }

        if (activeBudgets.isEmpty()) {
            insights.add(new FinancialInsightResponse(
                    "INFO",
                    "No Budgets Configured",
                    "Create monthly budgets for your main expense categories to enable automatic threshold alerts.",
                    "bi-lightbulb"
            ));
        } else if (!anyExceeded && !anyWarning) {
            insights.add(new FinancialInsightResponse(
                    "SUCCESS",
                    "Budgets on Track",
                    "All " + activeBudgets.size() + " active category budgets are within their designated thresholds.",
                    "bi-shield-check"
            ));
        }

        return insights;
    }

    private PeriodRange resolvePeriodRange(String periodStr) {
        LocalDate now = LocalDate.now();
        YearMonth currentYm = YearMonth.from(now);

        if ("ALL_TIME".equalsIgnoreCase(periodStr)) {
            return new PeriodRange("ALL_TIME", "All Time", null, null);
        }

        if (periodStr == null || periodStr.trim().isEmpty() || "THIS_MONTH".equalsIgnoreCase(periodStr)) {
            return new PeriodRange("THIS_MONTH", "This Month", currentYm.atDay(1), currentYm.atEndOfMonth());
        }

        if ("LAST_MONTH".equalsIgnoreCase(periodStr)) {
            YearMonth lastYm = currentYm.minusMonths(1);
            return new PeriodRange("LAST_MONTH", "Last Month", lastYm.atDay(1), lastYm.atEndOfMonth());
        }

        if ("LAST_3_MONTHS".equalsIgnoreCase(periodStr)) {
            YearMonth startYm = currentYm.minusMonths(2);
            return new PeriodRange("LAST_3_MONTHS", "Last 3 Months", startYm.atDay(1), currentYm.atEndOfMonth());
        }

        if ("LAST_6_MONTHS".equalsIgnoreCase(periodStr)) {
            YearMonth startYm = currentYm.minusMonths(5);
            return new PeriodRange("LAST_6_MONTHS", "Last 6 Months", startYm.atDay(1), currentYm.atEndOfMonth());
        }

        if ("THIS_YEAR".equalsIgnoreCase(periodStr)) {
            LocalDate startOfYear = LocalDate.of(now.getYear(), 1, 1);
            LocalDate endOfYear = LocalDate.of(now.getYear(), 12, 31);
            return new PeriodRange("THIS_YEAR", "This Year (" + now.getYear() + ")", startOfYear, endOfYear);
        }

        return new PeriodRange("THIS_MONTH", "This Month", currentYm.atDay(1), currentYm.atEndOfMonth());
    }

    private static class PeriodRange {
        final String periodCode;
        final String displayLabel;
        final LocalDate startDate;
        final LocalDate endDate;

        PeriodRange(String periodCode, String displayLabel, LocalDate startDate, LocalDate endDate) {
            this.periodCode = periodCode;
            this.displayLabel = displayLabel;
            this.startDate = startDate;
            this.endDate = endDate;
        }

        boolean isAllTime() {
            return "ALL_TIME".equalsIgnoreCase(periodCode) || (startDate == null && endDate == null);
        }
    }
}
