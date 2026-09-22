package com.fintrack.service;

import com.fintrack.dto.response.CategorySpendingResponse;
import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.MonthlyAnalyticsResponse;
import com.fintrack.entity.TransactionType;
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

    public DashboardService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(Long userId) {
        // Total overall income and expenses
        BigDecimal totalIncome = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.INCOME);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;

        BigDecimal totalExpenses = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.EXPENSE);
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;

        BigDecimal balance = totalIncome.subtract(totalExpenses);

        // Current month range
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

        // Highest spending category in current month (or all-time fallback)
        List<Object[]> categorySpending = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                userId, startOfMonth, endOfMonth);

        String highestCategory = "None";
        BigDecimal highestAmount = BigDecimal.ZERO;

        if (!categorySpending.isEmpty()) {
            Object[] top = categorySpending.get(0);
            highestCategory = (String) top[1];
            highestAmount = (BigDecimal) top[2];
        } else {
            // Fallback to all-time top category if current month is empty
            List<Object[]> allTimeSpending = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                    userId, LocalDate.of(2000, 1, 1), endOfMonth);
            if (!allTimeSpending.isEmpty()) {
                Object[] top = allTimeSpending.get(0);
                highestCategory = (String) top[1];
                highestAmount = (BigDecimal) top[2];
            }
        }

        return new DashboardSummaryResponse(
                totalIncome,
                totalExpenses,
                balance,
                currentMonthIncome,
                currentMonthExpenses,
                highestCategory,
                highestAmount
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

        // Map key: "YYYY-MM" -> Map<TransactionType, BigDecimal>
        Map<String, Map<TransactionType, BigDecimal>> aggregationMap = new HashMap<>();

        for (Object[] row : rawData) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            TransactionType type = (TransactionType) row[2];
            BigDecimal amount = (BigDecimal) row[3];

            String key = String.format("%04d-%02d", year, month);
            aggregationMap.computeIfAbsent(key, k -> new HashMap<>()).put(type, amount);
        }

        // Build continuous months list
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
    public List<CategorySpendingResponse> getCategorySpending(Long userId, Integer month, Integer year) {
        LocalDate startDate;
        LocalDate endDate;

        if (month != null && year != null) {
            YearMonth ym = YearMonth.of(year, month);
            startDate = ym.atDay(1);
            endDate = ym.atEndOfMonth();
        } else {
            // Default to current month
            YearMonth currentYm = YearMonth.now();
            startDate = currentYm.atDay(1);
            endDate = currentYm.atEndOfMonth();
        }

        List<Object[]> results = transactionRepository.findCategorySpendingByUserIdAndDateRange(
                userId, startDate, endDate);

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
}
