package com.fintrack.controller;

import com.fintrack.dto.request.BudgetRequest;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.BudgetResponse;
import com.fintrack.security.UserPrincipal;
import com.fintrack.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getBudgets(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<BudgetResponse> budgets = budgetService.getBudgets(principal.getId(), month, year);
        return ResponseEntity.ok(ApiResponse.success("Budgets retrieved successfully", budgets));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            @Valid @RequestBody BudgetRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        BudgetResponse created = budgetService.createBudget(principal.getId(), request);
        return new ResponseEntity<>(
                ApiResponse.success("Budget created successfully", created),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/batch")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> updateBudgetsBatch(
            @Valid @RequestBody List<com.fintrack.dto.request.BudgetBatchUpdateRequest> requests,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<BudgetResponse> updated = budgetService.updateBudgetsBatch(principal.getId(), requests);
        return ResponseEntity.ok(ApiResponse.success("Monthly budgets updated successfully", updated));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetResponse>> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody com.fintrack.dto.request.BudgetUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        BudgetResponse updated = budgetService.updateBudget(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Budget updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBudget(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        budgetService.deleteBudget(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Budget deleted successfully"));
    }
}
