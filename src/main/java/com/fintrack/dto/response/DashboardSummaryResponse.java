package com.fintrack.dto.response;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal balance; // Net Balance (totalIncome - totalExpenses)
    private BigDecimal currentMonthIncome;
    private BigDecimal currentMonthExpenses;
    private BigDecimal periodIncome;
    private BigDecimal periodExpenses;
    private BigDecimal periodNet;
    private String period;
    private String periodLabel;
    private String highestSpendingCategory;
    private BigDecimal highestSpendingAmount;

    public DashboardSummaryResponse() {
        this.totalIncome = BigDecimal.ZERO;
        this.totalExpenses = BigDecimal.ZERO;
        this.balance = BigDecimal.ZERO;
        this.currentMonthIncome = BigDecimal.ZERO;
        this.currentMonthExpenses = BigDecimal.ZERO;
        this.periodIncome = BigDecimal.ZERO;
        this.periodExpenses = BigDecimal.ZERO;
        this.periodNet = BigDecimal.ZERO;
        this.period = "THIS_MONTH";
        this.periodLabel = "This Month";
        this.highestSpendingCategory = "None";
        this.highestSpendingAmount = BigDecimal.ZERO;
    }

    public DashboardSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpenses, BigDecimal balance,
                                    BigDecimal currentMonthIncome, BigDecimal currentMonthExpenses,
                                    BigDecimal periodIncome, BigDecimal periodExpenses, BigDecimal periodNet,
                                    String period, String periodLabel,
                                    String highestSpendingCategory, BigDecimal highestSpendingAmount) {
        this.totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        this.totalExpenses = totalExpenses != null ? totalExpenses : BigDecimal.ZERO;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.currentMonthIncome = currentMonthIncome != null ? currentMonthIncome : BigDecimal.ZERO;
        this.currentMonthExpenses = currentMonthExpenses != null ? currentMonthExpenses : BigDecimal.ZERO;
        this.periodIncome = periodIncome != null ? periodIncome : BigDecimal.ZERO;
        this.periodExpenses = periodExpenses != null ? periodExpenses : BigDecimal.ZERO;
        this.periodNet = periodNet != null ? periodNet : BigDecimal.ZERO;
        this.period = period;
        this.periodLabel = periodLabel;
        this.highestSpendingCategory = highestSpendingCategory != null ? highestSpendingCategory : "None";
        this.highestSpendingAmount = highestSpendingAmount != null ? highestSpendingAmount : BigDecimal.ZERO;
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

    public BigDecimal getPeriodIncome() {
        return periodIncome;
    }

    public void setPeriodIncome(BigDecimal periodIncome) {
        this.periodIncome = periodIncome;
    }

    public BigDecimal getPeriodExpenses() {
        return periodExpenses;
    }

    public void setPeriodExpenses(BigDecimal periodExpenses) {
        this.periodExpenses = periodExpenses;
    }

    public BigDecimal getPeriodNet() {
        return periodNet;
    }

    public void setPeriodNet(BigDecimal periodNet) {
        this.periodNet = periodNet;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getPeriodLabel() {
        return periodLabel;
    }

    public void setPeriodLabel(String periodLabel) {
        this.periodLabel = periodLabel;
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
