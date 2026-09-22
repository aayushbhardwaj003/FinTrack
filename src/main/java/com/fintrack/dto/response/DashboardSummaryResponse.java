package com.fintrack.dto.response;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal balance;
    private BigDecimal currentMonthIncome;
    private BigDecimal currentMonthExpenses;
    private String highestSpendingCategory;
    private BigDecimal highestSpendingAmount;

    public DashboardSummaryResponse() {
        this.totalIncome = BigDecimal.ZERO;
        this.totalExpenses = BigDecimal.ZERO;
        this.balance = BigDecimal.ZERO;
        this.currentMonthIncome = BigDecimal.ZERO;
        this.currentMonthExpenses = BigDecimal.ZERO;
        this.highestSpendingCategory = "None";
        this.highestSpendingAmount = BigDecimal.ZERO;
    }

    public DashboardSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpenses, BigDecimal balance,
                                    BigDecimal currentMonthIncome, BigDecimal currentMonthExpenses,
                                    String highestSpendingCategory, BigDecimal highestSpendingAmount) {
        this.totalIncome = totalIncome;
        this.totalExpenses = totalExpenses;
        this.balance = balance;
        this.currentMonthIncome = currentMonthIncome;
        this.currentMonthExpenses = currentMonthExpenses;
        this.highestSpendingCategory = highestSpendingCategory;
        this.highestSpendingAmount = highestSpendingAmount;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getCurrentMonthIncome() {
        return currentMonthIncome;
    }

    public void setCurrentMonthIncome(BigDecimal currentMonthIncome) {
        this.currentMonthIncome = currentMonthIncome;
    }

    public BigDecimal getCurrentMonthExpenses() {
        return currentMonthExpenses;
    }

    public void setCurrentMonthExpenses(BigDecimal currentMonthExpenses) {
        this.currentMonthExpenses = currentMonthExpenses;
    }

    public String getHighestSpendingCategory() {
        return highestSpendingCategory;
    }

    public void setHighestSpendingCategory(String highestSpendingCategory) {
        this.highestSpendingCategory = highestSpendingCategory;
    }

    public BigDecimal getHighestSpendingAmount() {
        return highestSpendingAmount;
    }

    public void setHighestSpendingAmount(BigDecimal highestSpendingAmount) {
        this.highestSpendingAmount = highestSpendingAmount;
    }
}
