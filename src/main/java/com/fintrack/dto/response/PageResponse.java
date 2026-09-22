package com.fintrack.dto.response;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private BigDecimal filteredIncome;
    private BigDecimal filteredExpense;
    private BigDecimal filteredNet;

    public PageResponse() {
        this.content = Collections.emptyList();
        this.filteredIncome = BigDecimal.ZERO;
        this.filteredExpense = BigDecimal.ZERO;
        this.filteredNet = BigDecimal.ZERO;
    }

    public PageResponse(List<T> content, int page, int size, long totalElements, int totalPages,
                        boolean first, boolean last, BigDecimal filteredIncome,
                        BigDecimal filteredExpense, BigDecimal filteredNet) {
        this.content = content != null ? content : Collections.emptyList();
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
        this.filteredIncome = filteredIncome != null ? filteredIncome : BigDecimal.ZERO;
        this.filteredExpense = filteredExpense != null ? filteredExpense : BigDecimal.ZERO;
        this.filteredNet = filteredNet != null ? filteredNet : BigDecimal.ZERO;
    }

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public BigDecimal getFilteredIncome() {
        return filteredIncome;
    }

    public void setFilteredIncome(BigDecimal filteredIncome) {
        this.filteredIncome = filteredIncome;
    }

    public BigDecimal getFilteredExpense() {
        return filteredExpense;
    }

    public void setFilteredExpense(BigDecimal filteredExpense) {
        this.filteredExpense = filteredExpense;
    }

    public BigDecimal getFilteredNet() {
        return filteredNet;
    }

    public void setFilteredNet(BigDecimal filteredNet) {
        this.filteredNet = filteredNet;
    }
}
