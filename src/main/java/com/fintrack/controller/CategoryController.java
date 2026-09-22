package com.fintrack.controller;

import com.fintrack.dto.request.CategoryRequest;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.CategoryResponse;
import com.fintrack.entity.CategoryType;
import com.fintrack.security.UserPrincipal;
import com.fintrack.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories(
            @RequestParam(required = false) CategoryType type,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<CategoryResponse> categories = categoryService.getCategories(principal.getId(), type);
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved successfully", categories));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        CategoryResponse created = categoryService.createCategory(principal.getId(), request);
        return new ResponseEntity<>(
                ApiResponse.success("Category created successfully", created),
                HttpStatus.CREATED
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        categoryService.deleteCategory(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully"));
    }
}
