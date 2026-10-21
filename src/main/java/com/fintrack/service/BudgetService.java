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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgets(Long userId, Integer month, Integer year) {
        int targetMonth = (month != null) ? month : LocalDate.now().getMonthValue();
        int targetYear = (year != null) ? year : LocalDate.now().getYear();

        List<Budget> budgets = budgetRepository.findByUserIdAndMonthAndYear(userId, targetMonth, targetYear);

        YearMonth ym = YearMonth.of(targetYear, targetMonth);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        return budgets.stream()
                .map(budget -> buildBudgetResponse(userId, budget, startDate, endDate))
                .collect(Collectors.toList());
    }

    @Transactional
    public BudgetResponse createBudget(Long userId, BudgetRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = categoryRepository.findByIdAvailableForUser(request.getCategoryId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        if (category.getType() != CategoryType.EXPENSE) {
            throw new BadRequestException("Budgets can only be created for EXPENSE categories");
        }

        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                userId, request.getCategoryId(), request.getMonth(), request.getYear())) {
            String monthName = Month.of(request.getMonth()).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            throw new DuplicateResourceException(
                    "Budget already exists for " + category.getName() + " in " + monthName + " " + request.getYear() + "."
            );
        }

        Budget budget = new Budget(user, category, request.getAmount(), request.getMonth(), request.getYear());
        Budget saved = budgetRepository.save(budget);

        YearMonth ym = YearMonth.of(saved.getYear(), saved.getMonth());
        return buildBudgetResponse(userId, saved, ym.atDay(1), ym.atEndOfMonth());
    }

    @Transactional
    public BudgetResponse updateBudget(Long userId, Long budgetId, com.fintrack.dto.request.BudgetUpdateRequest request) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found or access denied for ID: " + budgetId));

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Budget amount must be greater than 0");
        }

        if (request.getCategoryId() != null && !request.getCategoryId().equals(budget.getCategory().getId())) {
            Category category = categoryRepository.findByIdAvailableForUser(request.getCategoryId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

            if (category.getType() != CategoryType.EXPENSE) {
                throw new BadRequestException("Budgets can only be created for EXPENSE categories");
            }
            budget.setCategory(category);
        }

        int targetMonth = request.getMonth() != null ? request.getMonth() : budget.getMonth();
        int targetYear = request.getYear() != null ? request.getYear() : budget.getYear();

        if (targetMonth != budget.getMonth() || targetYear != budget.getYear()) {
            boolean isDuplicate = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                            userId, budget.getCategory().getId(), targetMonth, targetYear)
                    .filter(existing -> !existing.getId().equals(budgetId))
                    .isPresent();

            if (isDuplicate) {
                String monthName = Month.of(targetMonth).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                throw new DuplicateResourceException(
                        "Budget already exists for " + budget.getCategory().getName() + " in " + monthName + " " + targetYear + "."
                );
            }

            budget.setMonth(targetMonth);
            budget.setYear(targetYear);
        }

        budget.setAmount(request.getAmount());

        Budget updated = budgetRepository.save(budget);

        YearMonth ym = YearMonth.of(updated.getYear(), updated.getMonth());
        return buildBudgetResponse(userId, updated, ym.atDay(1), ym.atEndOfMonth());
    }

    @Transactional
    public BudgetResponse updateBudget(Long userId, Long budgetId, BudgetRequest request) {
        return updateBudget(userId, budgetId, new com.fintrack.dto.request.BudgetUpdateRequest(
                request.getAmount(), request.getCategoryId(), request.getMonth(), request.getYear()
        ));
    }

    @Transactional
    public List<BudgetResponse> updateBudgetsBatch(Long userId, List<com.fintrack.dto.request.BudgetBatchUpdateRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return Collections.emptyList();
        }

        List<BudgetResponse> responses = new ArrayList<>();
        for (com.fintrack.dto.request.BudgetBatchUpdateRequest item : requests) {
            Budget budget = budgetRepository.findByIdAndUserId(item.getId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Budget not found or access denied for ID: " + item.getId()));

            if (item.getAmount() == null || item.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BadRequestException("Budget amount must be positive for ID: " + item.getId());
            }

            budget.setAmount(item.getAmount());
            Budget updated = budgetRepository.save(budget);

            YearMonth ym = YearMonth.of(updated.getYear(), updated.getMonth());
            responses.add(buildBudgetResponse(userId, updated, ym.atDay(1), ym.atEndOfMonth()));
        }

        return responses;
    }

    @Transactional
    public void deleteBudget(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found or access denied for ID: " + budgetId));

        budgetRepository.delete(budget);
    }

    private BudgetResponse buildBudgetResponse(Long userId, Budget budget, LocalDate startDate, LocalDate endDate) {
        BigDecimal spent = transactionRepository.sumSpendingByUserIdAndCategoryAndDateRange(
                userId, budget.getCategory().getId(), startDate, endDate);

        if (spent == null) {
            spent = BigDecimal.ZERO;
        }

        BigDecimal budgetAmount = budget.getAmount();
        BigDecimal remaining = budgetAmount.subtract(spent);
        BigDecimal exceededAmount = BigDecimal.ZERO;
        if (spent.compareTo(budgetAmount) > 0) {
            exceededAmount = spent.subtract(budgetAmount);
        }

        double utilization = 0.0;
        if (budgetAmount.compareTo(BigDecimal.ZERO) > 0) {
            utilization = spent.divide(budgetAmount, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        String status;
        if (utilization > 100.0) {
            status = "EXCEEDED";
        } else if (utilization > 90.0) {
            status = "CRITICAL";
        } else if (utilization >= 75.0) {
            status = "WARNING";
        } else {
            status = "NORMAL";
        }

        return new BudgetResponse(
                budget.getId(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budgetAmount,
                spent,
                remaining,
                exceededAmount,
                utilization,
                status,
                budget.getMonth(),
                budget.getYear(),
                budget.getCreatedAt()
        );
    }
}
