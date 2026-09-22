package com.fintrack.controller;

import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.CategorySpendingResponse;
import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.FinancialInsightResponse;
import com.fintrack.dto.response.MonthlyAnalyticsResponse;
import com.fintrack.security.UserPrincipal;
import com.fintrack.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            @RequestParam(required = false, defaultValue = "THIS_MONTH") String period,
            @AuthenticationPrincipal UserPrincipal principal) {
        DashboardSummaryResponse summary = dashboardService.getSummary(principal.getId(), period);
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary retrieved successfully", summary));
    }

    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse<List<MonthlyAnalyticsResponse>>> getMonthlyAnalytics(
            @RequestParam(defaultValue = "6") int months,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<MonthlyAnalyticsResponse> monthly = dashboardService.getMonthlyAnalytics(principal.getId(), months);
        return ResponseEntity.ok(ApiResponse.success("Monthly analytics retrieved successfully", monthly));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategorySpendingResponse>>> getCategorySpending(
            @RequestParam(required = false, defaultValue = "THIS_MONTH") String period,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<CategorySpendingResponse> categorySpending = dashboardService.getCategorySpending(
                principal.getId(), period, month, year);
        return ResponseEntity.ok(ApiResponse.success("Category spending retrieved successfully", categorySpending));
    }

    @GetMapping("/insights")
    public ResponseEntity<ApiResponse<List<FinancialInsightResponse>>> getFinancialInsights(
            @RequestParam(required = false, defaultValue = "THIS_MONTH") String period,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<FinancialInsightResponse> insights = dashboardService.getFinancialInsights(principal.getId(), period);
        return ResponseEntity.ok(ApiResponse.success("Financial insights retrieved successfully", insights));
    }
}
