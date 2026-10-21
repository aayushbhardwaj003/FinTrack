package com.fintrack.service;

import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.FinancialInsightResponse;
import com.fintrack.entity.Budget;
import com.fintrack.entity.Category;
import com.fintrack.entity.CategoryType;
import com.fintrack.entity.TransactionType;
import com.fintrack.entity.User;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private User user;
    private Category foodCategory;

    @BeforeEach
    void setUp() {
        user = new User("Bob", "bob@example.com", "pass123");
        user.setId(2L);

        foodCategory = new Category("Food & Dining", CategoryType.EXPENSE, null);
        foodCategory.setId(10L);
    }

    @Test
    void getSummary_CalculatesPeriodAndAllTimeMetrics() {
        when(transactionRepository.sumAmountByUserIdAndType(2L, TransactionType.INCOME))
                .thenReturn(BigDecimal.valueOf(50000));
        when(transactionRepository.sumAmountByUserIdAndType(2L, TransactionType.EXPENSE))
                .thenReturn(BigDecimal.valueOf(30000));

        when(transactionRepository.sumAmountByUserIdAndTypeAndDateRange(eq(2L), eq(TransactionType.INCOME), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(25000));
        when(transactionRepository.sumAmountByUserIdAndTypeAndDateRange(eq(2L), eq(TransactionType.EXPENSE), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(15000));

        Object[] topCat = new Object[]{10L, "Food & Dining", BigDecimal.valueOf(8000)};
        when(transactionRepository.findCategorySpendingByUserIdAndDateRange(eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(topCat));

        DashboardSummaryResponse response = dashboardService.getSummary(2L, "THIS_MONTH");

        assertNotNull(response);
        // Primary metrics represent the requested period
        assertEquals(BigDecimal.valueOf(25000), response.getTotalIncome());
        assertEquals(BigDecimal.valueOf(15000), response.getTotalExpenses());
        assertEquals(BigDecimal.valueOf(10000), response.getBalance()); // Net Balance = 25000 - 15000
        assertEquals(BigDecimal.valueOf(10000), response.getNetBalance());
        // Period metrics
        assertEquals(BigDecimal.valueOf(25000), response.getPeriodIncome());
        assertEquals(BigDecimal.valueOf(15000), response.getPeriodExpenses());
        assertEquals(BigDecimal.valueOf(10000), response.getPeriodNet());
        // All-time metrics
        assertEquals(BigDecimal.valueOf(50000), response.getAllTimeIncome());
        assertEquals(BigDecimal.valueOf(30000), response.getAllTimeExpenses());
        assertEquals(BigDecimal.valueOf(20000), response.getAllTimeBalance());
        assertEquals("Food & Dining", response.getHighestSpendingCategory());
        assertEquals(BigDecimal.valueOf(8000), response.getHighestSpendingAmount());
    }

    @Test
    void getFinancialInsights_ExceededBudgetAndHealthySavingsRate() {
        // Income = 60,000, Expenses = 30,000 -> Savings = 30,000 (50% savings rate)
        when(transactionRepository.sumAmountByUserIdAndTypeAndDateRange(eq(2L), eq(TransactionType.INCOME), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(60000));
        when(transactionRepository.sumAmountByUserIdAndTypeAndDateRange(eq(2L), eq(TransactionType.EXPENSE), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(30000));

        // Top category = Food & Dining (₹15,000, 50% of expenses)
        Object[] topCat = new Object[]{10L, "Food & Dining", BigDecimal.valueOf(15000)};
        when(transactionRepository.findCategorySpendingByUserIdAndDateRange(eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(topCat));

        // Budget: Limit 10,000, Spent 12,000 -> Exceeded by 2,000
        Budget budget = new Budget(user, foodCategory, BigDecimal.valueOf(10000), LocalDate.now().getMonthValue(), LocalDate.now().getYear());
        when(budgetRepository.findByUserIdAndMonthAndYear(eq(2L), anyInt(), anyInt()))
                .thenReturn(Collections.singletonList(budget));

        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(eq(2L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(12000));

        List<FinancialInsightResponse> insights = dashboardService.getFinancialInsights(2L, "THIS_MONTH");

        assertNotNull(insights);
        assertTrue(insights.size() >= 3);

        // Verify savings rate insight
        FinancialInsightResponse savingsInsight = insights.stream()
                .filter(i -> "SUCCESS".equals(i.getType()) && i.getTitle().contains("Savings"))
                .findFirst().orElse(null);
        assertNotNull(savingsInsight);
        assertTrue(savingsInsight.getMessage().contains("50.0%"));

        // Verify top category insight
        FinancialInsightResponse topCatInsight = insights.stream()
                .filter(i -> i.getTitle().contains("Top Expenditure"))
                .findFirst().orElse(null);
        assertNotNull(topCatInsight);
        assertTrue(topCatInsight.getMessage().contains("Food & Dining"));

        // Verify budget overflow alert
        FinancialInsightResponse budgetAlert = insights.stream()
                .filter(i -> "ALERT".equals(i.getType()) && i.getTitle().contains("Budget Overflow"))
                .findFirst().orElse(null);
        assertNotNull(budgetAlert);
        assertTrue(budgetAlert.getMessage().contains("exceeded by"));
        assertTrue(budgetAlert.getMessage().contains("2000"));
    }
}
