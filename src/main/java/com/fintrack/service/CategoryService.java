package com.fintrack.service;

import com.fintrack.dto.request.CategoryRequest;
import com.fintrack.dto.response.CategoryResponse;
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
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            BudgetRepository budgetRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(Long userId, CategoryType type, Integer month, Integer year) {
        List<Category> categories;
        if (type != null) {
            categories = categoryRepository.findAllAvailableForUserAndType(userId, type);
        } else {
            categories = categoryRepository.findAllAvailableForUser(userId);
        }

        // Determine date range for transaction count and total amount statistics
        int targetMonth = (month != null) ? month : LocalDate.now().getMonthValue();
        int targetYear = (year != null) ? year : LocalDate.now().getYear();
        YearMonth ym = YearMonth.of(targetYear, targetMonth);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        List<Object[]> rawStats = transactionRepository.countAndSumByUserIdAndDateRange(userId, startDate, endDate);
        Map<Long, Object[]> statsMap = new HashMap<>();
        for (Object[] row : rawStats) {
            Long catId = ((Number) row[0]).longValue();
            statsMap.put(catId, row);
        }

        return categories.stream()
                .map(cat -> {
                    long count = 0;
                    BigDecimal sum = BigDecimal.ZERO;
                    if (statsMap.containsKey(cat.getId())) {
                        Object[] row = statsMap.get(cat.getId());
                        count = ((Number) row[1]).longValue();
                        sum = (BigDecimal) row[2];
                    }
                    return new CategoryResponse(
                            cat.getId(),
                            cat.getName(),
                            cat.getType(),
                            cat.isDefault(),
                            count,
                            sum
                    );
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponse createCategory(Long userId, CategoryRequest request) {
        String trimmedName = request.getName().trim();

        // Check if category name already exists in user custom categories or defaults for this type
        boolean existsInUser = categoryRepository.existsByNameIgnoreCaseAndTypeAndUserId(trimmedName, request.getType(), userId);
        boolean existsInDefaults = categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIsNull(trimmedName, request.getType());

        if (existsInUser || existsInDefaults) {
            throw new DuplicateResourceException(
                    "A category with name '" + trimmedName + "' and type '" + request.getType() + "' already exists"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = new Category(trimmedName, request.getType(), user);
        Category savedCategory = categoryRepository.save(category);

        return CategoryResponse.fromEntity(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(Long userId, Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        if (category.isDefault()) {
            throw new BadRequestException("Default system categories cannot be modified");
        }

        if (category.getUser() == null || !category.getUser().getId().equals(userId)) {
            throw new BadRequestException("You are not authorized to modify this category");
        }

        String trimmedName = request.getName().trim();

        // Verify duplicate name not present in defaults or other custom categories of this user
        boolean existsInDefaults = categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIsNull(trimmedName, request.getType());
        boolean existsInUser = categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIdAndIdNot(
                trimmedName, request.getType(), userId, categoryId);

        if (existsInDefaults || existsInUser) {
            throw new DuplicateResourceException(
                    "A category with name '" + trimmedName + "' and type '" + request.getType() + "' already exists"
            );
        }

        category.setName(trimmedName);
        category.setType(request.getType());

        Category updated = categoryRepository.save(category);
        return CategoryResponse.fromEntity(updated);
    }

    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        if (category.isDefault()) {
            throw new BadRequestException("Default system categories cannot be deleted");
        }

        if (category.getUser() == null || !category.getUser().getId().equals(userId)) {
            throw new BadRequestException("You are not authorized to delete this category");
        }

        if (transactionRepository.existsByCategoryId(categoryId)) {
            throw new BadRequestException("Cannot delete category because it has linked transactions. Please reassign or delete the transactions first.");
        }

        if (budgetRepository.existsByCategoryId(categoryId)) {
            throw new BadRequestException("Cannot delete category because it has linked budgets. Please delete the associated budgets first.");
        }

        categoryRepository.delete(category);
    }
}
