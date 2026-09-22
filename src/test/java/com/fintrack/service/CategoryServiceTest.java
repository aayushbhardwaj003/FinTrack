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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private CategoryService categoryService;

    private User user;
    private Category defaultCategory;
    private Category customCategory;

    @BeforeEach
    void setUp() {
        user = new User("Alice", "alice@example.com", "pass123");
        user.setId(1L);

        defaultCategory = new Category("Groceries", CategoryType.EXPENSE, null);
        defaultCategory.setId(10L);

        customCategory = new Category("Freelance Work", CategoryType.INCOME, user);
        customCategory.setId(20L);
    }

    @Test
    void getCategories_ReturnsCategoriesWithAggregatedStats() {
        when(categoryRepository.findAllAvailableForUser(1L))
                .thenReturn(Collections.singletonList(defaultCategory));

        Object[] statRow = new Object[]{10L, 5L, BigDecimal.valueOf(3500)};
        when(transactionRepository.countAndSumByUserIdAndDateRange(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(statRow));

        List<CategoryResponse> responses = categoryService.getCategories(1L, null, 9, 2026);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        CategoryResponse resp = responses.get(0);
        assertEquals("Groceries", resp.getName());
        assertTrue(resp.isDefault());
        assertEquals(5L, resp.getTransactionCount());
        assertEquals(BigDecimal.valueOf(3500), resp.getTotalAmount());
    }

    @Test
    void updateCategory_CustomCategory_Success() {
        CategoryRequest request = new CategoryRequest("Contract Work", CategoryType.INCOME);

        when(categoryRepository.findById(20L)).thenReturn(Optional.of(customCategory));
        when(categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIsNull("Contract Work", CategoryType.INCOME)).thenReturn(false);
        when(categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIdAndIdNot("Contract Work", CategoryType.INCOME, 1L, 20L)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse updated = categoryService.updateCategory(1L, 20L, request);

        assertNotNull(updated);
        assertEquals("Contract Work", updated.getName());
        assertEquals(CategoryType.INCOME, updated.getType());
    }

    @Test
    void updateCategory_DefaultCategory_ThrowsBadRequestException() {
        CategoryRequest request = new CategoryRequest("Supermarket", CategoryType.EXPENSE);

        when(categoryRepository.findById(10L)).thenReturn(Optional.of(defaultCategory));

        assertThrows(BadRequestException.class, () -> categoryService.updateCategory(1L, 10L, request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void updateCategory_DifferentUser_ThrowsBadRequestException() {
        CategoryRequest request = new CategoryRequest("Hustle", CategoryType.INCOME);

        when(categoryRepository.findById(20L)).thenReturn(Optional.of(customCategory));

        // User 99 tries to update User 1's category
        assertThrows(BadRequestException.class, () -> categoryService.updateCategory(99L, 20L, request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void updateCategory_DuplicateName_ThrowsDuplicateResourceException() {
        CategoryRequest request = new CategoryRequest("Groceries", CategoryType.EXPENSE);

        when(categoryRepository.findById(20L)).thenReturn(Optional.of(customCategory));
        when(categoryRepository.existsByNameIgnoreCaseAndTypeAndUserIsNull("Groceries", CategoryType.EXPENSE)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.updateCategory(1L, 20L, request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void deleteCategory_DefaultCategory_ThrowsBadRequestException() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(defaultCategory));

        assertThrows(BadRequestException.class, () -> categoryService.deleteCategory(1L, 10L));
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void deleteCategory_CustomCategory_Success() {
        when(categoryRepository.findById(20L)).thenReturn(Optional.of(customCategory));
        when(transactionRepository.existsByCategoryId(20L)).thenReturn(false);

        categoryService.deleteCategory(1L, 20L);

        verify(categoryRepository).delete(customCategory);
    }
}
