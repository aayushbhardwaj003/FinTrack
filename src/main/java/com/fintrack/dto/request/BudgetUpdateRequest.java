package com.fintrack.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class BudgetUpdateRequest {

    @NotNull(message = "Budget amount is required")
    @DecimalMin(value = "0.01", message = "Budget amount must be greater than 0")
    private BigDecimal amount;

    private Long categoryId;
    private Integer month;
    private Integer year;

    public BudgetUpdateRequest() {
    }

    public BudgetUpdateRequest(BigDecimal amount) {
        this.amount = amount;
    }

    public BudgetUpdateRequest(BigDecimal amount, Long categoryId, Integer month, Integer year) {
        this.amount = amount;
        this.categoryId = categoryId;
        this.month = month;
        this.year = year;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}
