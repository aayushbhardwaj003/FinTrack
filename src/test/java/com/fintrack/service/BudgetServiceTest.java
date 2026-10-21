package com.fintrack.service;

import com.fintrack.dto.request.BudgetRequest;
import com.fintrack.dto.response.BudgetResponse;
import com.fintrack.entity.Budget;
import com.fintrack.entity.Category;
import com.fintrack.entity.CategoryType;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.DuplicateResourceException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private BudgetService budgetService;

    private User user;
    private Category foodCategory;
    private Category salaryCategory;

    @BeforeEach
    void setUp() {
        user = new User("John Doe", "john@example.com", "secret123");
        user.setId(1L);

        foodCategory = new Category("Food", CategoryType.EXPENSE, null);
        foodCategory.setId(10L);

        salaryCategory = new Category("Salary", CategoryType.INCOME, null);
        salaryCategory.setId(20L);
    }

    @Test
    void createBudget_IncomeCategory_ThrowsBadRequestException() {
        BudgetRequest request = new BudgetRequest(20L, BigDecimal.valueOf(5000), 9, 2026);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAvailableForUser(20L, 1L)).thenReturn(Optional.of(salaryCategory));

        assertThrows(BadRequestException.class, () -> budgetService.createBudget(1L, request));
        verify(budgetRepository, never()).save(any());
    }

    @Test
    void createBudget_DuplicateCategoryMonthYear_ThrowsDuplicateResourceException() {
        BudgetRequest request = new BudgetRequest(10L, BigDecimal.valueOf(5000), 9, 2026);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAvailableForUser(10L, 1L)).thenReturn(Optional.of(foodCategory));
        when(budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(1L, 10L, 9, 2026)).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class, () -> budgetService.createBudget(1L, request));
        assertEquals("Budget already exists for Food in September 2026.", ex.getMessage());
        verify(budgetRepository, never()).save(any());
    }

    @Test
    void getBudgets_ThresholdCalculations() {
        // Budget = 10,000
        Budget budget = new Budget(user, foodCategory, BigDecimal.valueOf(10000), 9, 2026);
        budget.setId(101L);

        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 9, 2026))
                .thenReturn(Collections.singletonList(budget));

        // Test 1: Normal (< 75%), e.g., spent 5,000 -> 50%
        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(
                eq(1L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(5000));

        List<BudgetResponse> responses = budgetService.getBudgets(1L, 9, 2026);
        assertEquals(1, responses.size());
        assertEquals("NORMAL", responses.get(0).getStatus());
        assertEquals(50.0, responses.get(0).getUtilization());
        assertEquals(BigDecimal.valueOf(5000), responses.get(0).getRemaining());

        // Test 2: Warning (75% to 90%), e.g., spent 8,000 -> 80%
        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(
                eq(1L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(8000));

        responses = budgetService.getBudgets(1L, 9, 2026);
        assertEquals("WARNING", responses.get(0).getStatus());
        assertEquals(80.0, responses.get(0).getUtilization());

        // Test 3: Critical (90% to 100%), e.g., spent 9,500 -> 95%
        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(
                eq(1L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(9500));

        responses = budgetService.getBudgets(1L, 9, 2026);
        assertEquals("CRITICAL", responses.get(0).getStatus());
        assertEquals(95.0, responses.get(0).getUtilization());

        // Test 4: Exceeded (> 100%), e.g., spent 12,000 -> 120%
        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(
                eq(1L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(12000));

        responses = budgetService.getBudgets(1L, 9, 2026);
        assertEquals("EXCEEDED", responses.get(0).getStatus());
        assertEquals(120.0, responses.get(0).getUtilization());
        assertEquals(BigDecimal.valueOf(2000), responses.get(0).getExceededAmount());
    }

    @Test
    void updateBudget_AmountOnly_Success() {
        Budget budget = new Budget(user, foodCategory, BigDecimal.valueOf(12000), 9, 2026);
        budget.setId(101L);

        when(budgetRepository.findByIdAndUserId(101L, 1L)).thenReturn(Optional.of(budget));
        when(budgetRepository.save(any(Budget.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(eq(1L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(9550));

        com.fintrack.dto.request.BudgetUpdateRequest request = new com.fintrack.dto.request.BudgetUpdateRequest(BigDecimal.valueOf(15000));
        BudgetResponse response = budgetService.updateBudget(1L, 101L, request);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(15000), response.getAmount());
        assertEquals(BigDecimal.valueOf(9550), response.getSpent());
        assertEquals(BigDecimal.valueOf(5450), response.getRemaining());
        assertEquals(63.67, response.getUtilization());
        assertEquals("NORMAL", response.getStatus());
        assertEquals(BigDecimal.ZERO, response.getExceededAmount());
    }

    @Test
    void updateBudget_NegativeAmount_ThrowsBadRequestException() {
        Budget budget = new Budget(user, foodCategory, BigDecimal.valueOf(12000), 9, 2026);
        budget.setId(101L);

        when(budgetRepository.findByIdAndUserId(101L, 1L)).thenReturn(Optional.of(budget));

        com.fintrack.dto.request.BudgetUpdateRequest request = new com.fintrack.dto.request.BudgetUpdateRequest(BigDecimal.valueOf(-500));
        assertThrows(BadRequestException.class, () -> budgetService.updateBudget(1L, 101L, request));
        verify(budgetRepository, never()).save(any());
    }

    @Test
    void updateBudget_AnotherUserBudget_ThrowsResourceNotFoundException() {
        // User 2 tries to update User 1's budget 101
        when(budgetRepository.findByIdAndUserId(101L, 2L)).thenReturn(Optional.empty());

        com.fintrack.dto.request.BudgetUpdateRequest request = new com.fintrack.dto.request.BudgetUpdateRequest(BigDecimal.valueOf(15000));
        assertThrows(ResourceNotFoundException.class, () -> budgetService.updateBudget(2L, 101L, request));
        verify(budgetRepository, never()).save(any());
    }

    @Test
    void updateBudgetsBatch_Success() {
        Budget budget = new Budget(user, foodCategory, BigDecimal.valueOf(12000), 9, 2026);
        budget.setId(101L);

        when(budgetRepository.findByIdAndUserId(101L, 1L)).thenReturn(Optional.of(budget));
        when(budgetRepository.save(any(Budget.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(eq(1L), eq(10L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(9550));

        List<com.fintrack.dto.request.BudgetBatchUpdateRequest> batch = Collections.singletonList(
                new com.fintrack.dto.request.BudgetBatchUpdateRequest(101L, BigDecimal.valueOf(16000))
        );

        List<BudgetResponse> responses = budgetService.updateBudgetsBatch(1L, batch);
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(BigDecimal.valueOf(16000), responses.get(0).getAmount());
    }
}

