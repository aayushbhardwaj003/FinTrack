package com.fintrack.dto.response;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal balance; // Net Balance for period (totalIncome - totalExpenses)
    private BigDecimal netBalance; // Direct alias for balance (matches Step 4)
    private BigDecimal allTimeIncome;
    private BigDecimal allTimeExpenses;
    private BigDecimal allTimeBalance;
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
        this.netBalance = BigDecimal.ZERO;
        this.allTimeIncome = BigDecimal.ZERO;
        this.allTimeExpenses = BigDecimal.ZERO;
        this.allTimeBalance = BigDecimal.ZERO;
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
        this(totalIncome, totalExpenses, balance, currentMonthIncome, currentMonthExpenses,
                periodIncome, periodExpenses, periodNet, period, periodLabel,
                highestSpendingCategory, highestSpendingAmount, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public DashboardSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpenses, BigDecimal balance,
                                    BigDecimal currentMonthIncome, BigDecimal currentMonthExpenses,
                                    BigDecimal periodIncome, BigDecimal periodExpenses, BigDecimal periodNet,
                                    String period, String periodLabel,
                                    String highestSpendingCategory, BigDecimal highestSpendingAmount,
                                    BigDecimal allTimeIncome, BigDecimal allTimeExpenses, BigDecimal allTimeBalance) {
        this.totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        this.totalExpenses = totalExpenses != null ? totalExpenses : BigDecimal.ZERO;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.netBalance = this.balance;
        this.currentMonthIncome = currentMonthIncome != null ? currentMonthIncome : BigDecimal.ZERO;
        this.currentMonthExpenses = currentMonthExpenses != null ? currentMonthExpenses : BigDecimal.ZERO;
        this.periodIncome = periodIncome != null ? periodIncome : BigDecimal.ZERO;
        this.periodExpenses = periodExpenses != null ? periodExpenses : BigDecimal.ZERO;
        this.periodNet = periodNet != null ? periodNet : BigDecimal.ZERO;
        this.period = period;
        this.periodLabel = periodLabel;
        this.highestSpendingCategory = highestSpendingCategory != null ? highestSpendingCategory : "None";
        this.highestSpendingAmount = highestSpendingAmount != null ? highestSpendingAmount : BigDecimal.ZERO;
        this.allTimeIncome = allTimeIncome != null ? allTimeIncome : BigDecimal.ZERO;
        this.allTimeExpenses = allTimeExpenses != null ? allTimeExpenses : BigDecimal.ZERO;
        this.allTimeBalance = allTimeBalance != null ? allTimeBalance : BigDecimal.ZERO;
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
        this.netBalance = balance;
    }

    public BigDecimal getNetBalance() {
        return netBalance != null ? netBalance : balance;
    }

    public void setNetBalance(BigDecimal netBalance) {
        this.netBalance = netBalance;
        this.balance = netBalance;
    }

    public BigDecimal getAllTimeIncome() {
        return allTimeIncome;
    }

    public void setAllTimeIncome(BigDecimal allTimeIncome) {
        this.allTimeIncome = allTimeIncome;
    }

    public BigDecimal getAllTimeExpenses() {
        return allTimeExpenses;
    }

    public void setAllTimeExpenses(BigDecimal allTimeExpenses) {
        this.allTimeExpenses = allTimeExpenses;
    }

    public BigDecimal getAllTimeBalance() {
        return allTimeBalance;
    }

    public void setAllTimeBalance(BigDecimal allTimeBalance) {
        this.allTimeBalance = allTimeBalance;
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
