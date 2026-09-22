package com.fintrack.service;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.PageResponse;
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
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TransactionService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getTransactions(
            Long userId,
            TransactionType type,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate,
            String search,
            int page,
            int size,
            String sortBy,
            String sortDirection) {

        Specification<Transaction> spec = buildSpecification(userId, type, categoryId, startDate, endDate, search);

        // Compute filtered income and expense across all matching records
        BigDecimal filteredIncome = BigDecimal.ZERO;
        BigDecimal filteredExpense = BigDecimal.ZERO;

        if (entityManager != null) {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Object[]> sumQuery = cb.createQuery(Object[].class);
            Root<Transaction> sumRoot = sumQuery.from(Transaction.class);
            Predicate sumPredicate = spec.toPredicate(sumRoot, sumQuery, cb);
            if (sumPredicate != null) {
                sumQuery.where(sumPredicate);
            }
            sumQuery.multiselect(
                    sumRoot.get("type"),
                    cb.coalesce(cb.sum(sumRoot.get("amount")), BigDecimal.ZERO)
            );
            sumQuery.groupBy(sumRoot.get("type"));

            List<Object[]> sumResults = entityManager.createQuery(sumQuery).getResultList();
            for (Object[] row : sumResults) {
                TransactionType rowType = (TransactionType) row[0];
                BigDecimal sum = (BigDecimal) row[1];
                if (rowType == TransactionType.INCOME) {
                    filteredIncome = sum;
                } else if (rowType == TransactionType.EXPENSE) {
                    filteredExpense = sum;
                }
            }
        }
        BigDecimal filteredNet = filteredIncome.subtract(filteredExpense);

        Sort sort = buildSort(sortBy, sortDirection);
        int pageNum = Math.max(page, 0);
        int pageSize = (size > 0) ? Math.min(size, 1000) : 10;
        Pageable pageable = PageRequest.of(pageNum, pageSize, sort);

        Page<Transaction> pageResult = transactionRepository.findAll(spec, pageable);
        List<TransactionResponse> content = pageResult.getContent().stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());

        return new PageResponse<>(
                content,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isFirst(),
                pageResult.isLast(),
                filteredIncome,
                filteredExpense,
                filteredNet
        );
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(
            Long userId,
            TransactionType type,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate,
            String search,
            String sortBy,
            String sortDirection) {

        Specification<Transaction> spec = buildSpecification(userId, type, categoryId, startDate, endDate, search);
        Sort sort = buildSort(sortBy, sortDirection);

        List<Transaction> transactions = transactionRepository.findAll(spec, sort);
        return transactions.stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found or access denied for ID: " + transactionId));

        return TransactionResponse.fromEntity(transaction);
    }

    @Transactional
    public TransactionResponse createTransaction(Long userId, TransactionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = categoryRepository.findByIdAvailableForUser(request.getCategoryId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found or invalid with id: " + request.getCategoryId()));

        validateCategoryTypeMatch(request.getType(), category.getType());

        Transaction transaction = new Transaction(
                user,
                category,
                request.getAmount(),
                request.getType(),
                request.getDescription() != null ? request.getDescription().trim() : null,
                request.getTransactionDate()
        );

        Transaction saved = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(saved);
    }

    @Transactional
    public TransactionResponse updateTransaction(Long userId, Long transactionId, TransactionRequest request) {
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found or access denied for ID: " + transactionId));

        Category category = categoryRepository.findByIdAvailableForUser(request.getCategoryId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found or invalid with id: " + request.getCategoryId()));

        validateCategoryTypeMatch(request.getType(), category.getType());

        transaction.setAmount(request.getAmount());
        transaction.setType(request.getType());
        transaction.setCategory(category);
        transaction.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        transaction.setTransactionDate(request.getTransactionDate());

        Transaction updated = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(updated);
    }

    @Transactional
    public void deleteTransaction(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found or access denied for ID: " + transactionId));

        transactionRepository.delete(transaction);
    }

    private Specification<Transaction> buildSpecification(
            Long userId,
            TransactionType type,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Strictly scope to authenticated user
            predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));

            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }

            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("transactionDate"), startDate));
            }

            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("transactionDate"), endDate));
            }

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);
                Predicate catMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("category").get("name")), searchPattern);
                predicates.add(criteriaBuilder.or(descMatch, catMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Sort buildSort(String sortBy, String sortDirection) {
        String sortField = "transactionDate";
        if ("amount".equalsIgnoreCase(sortBy)) {
            sortField = "amount";
        }

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, sortField);

        if ("transactionDate".equals(sortField)) {
            sort = sort.and(Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        return sort;
    }

    private void validateCategoryTypeMatch(TransactionType transactionType, CategoryType categoryType) {
        if ((transactionType == TransactionType.INCOME && categoryType != CategoryType.INCOME) ||
            (transactionType == TransactionType.EXPENSE && categoryType != CategoryType.EXPENSE)) {
            throw new BadRequestException("Transaction type '" + transactionType +
                    "' does not match category type '" + categoryType + "'");
        }
    }
}
