package com.fintrack.service;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.Category;
import com.fintrack.entity.CategoryType;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.TransactionType;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User user1;
    private Category foodCategory;
    private Category salaryCategory;

    @BeforeEach
    void setUp() {
        user1 = new User("User One", "user1@example.com", "pass123");
        user1.setId(1L);

        foodCategory = new Category("Food", CategoryType.EXPENSE, null);
        foodCategory.setId(5L);

        salaryCategory = new Category("Salary", CategoryType.INCOME, null);
        salaryCategory.setId(1L);
    }

    @Test
    void createTransaction_Expense_Success() {
        TransactionRequest request = new TransactionRequest(
                BigDecimal.valueOf(1500),
                TransactionType.EXPENSE,
                5L,
                "Grocery shopping",
                LocalDate.now()
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(categoryRepository.findByIdAvailableForUser(5L, 1L)).thenReturn(Optional.of(foodCategory));

        Transaction savedTx = new Transaction(user1, foodCategory, BigDecimal.valueOf(1500), TransactionType.EXPENSE, "Grocery shopping", LocalDate.now());
        savedTx.setId(100L);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);

        TransactionResponse response = transactionService.createTransaction(1L, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(BigDecimal.valueOf(1500), response.getAmount());
        assertEquals("Food", response.getCategoryName());
        assertEquals(TransactionType.EXPENSE, response.getType());
    }

    @Test
    void createTransaction_TypeMismatch_ThrowsBadRequestException() {
        // Trying to save an EXPENSE transaction under an INCOME category (Salary)
        TransactionRequest request = new TransactionRequest(
                BigDecimal.valueOf(500),
                TransactionType.EXPENSE,
                1L,
                "Invalid assignment",
                LocalDate.now()
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(categoryRepository.findByIdAvailableForUser(1L, 1L)).thenReturn(Optional.of(salaryCategory));

        assertThrows(BadRequestException.class, () -> transactionService.createTransaction(1L, request));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void getTransactionById_AnotherUser_ThrowsResourceNotFoundException() {
        // Transaction exists for User 2, but User 1 tries to access it
        when(transactionRepository.findByIdAndUserId(200L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> transactionService.getTransactionById(1L, 200L));
    }
}
