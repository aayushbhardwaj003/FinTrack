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

import java.util.List;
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
    public List<CategoryResponse> getCategories(Long userId, CategoryType type) {
        List<Category> categories;
        if (type != null) {
            categories = categoryRepository.findAllAvailableForUserAndType(userId, type);
        } else {
            categories = categoryRepository.findAllAvailableForUser(userId);
        }
        return categories.stream()
                .map(CategoryResponse::fromEntity)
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
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        if (category.isDefault()) {
            throw new BadRequestException("Default system categories cannot be deleted");
        }

        if (!category.getUser().getId().equals(userId)) {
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
