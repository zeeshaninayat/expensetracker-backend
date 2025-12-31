package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionDTO {
    private Long transactionId;
    private String transactionName;
    private BigDecimal amount;
    private String type;
    private String category;
    private LocalDateTime createdAt;
    private Long userId;
    private LocalDate transactionDate;
    private Long accountId;

    public TransactionDTO() {
    }

    public TransactionDTO(Long transactionId, String transactionName, BigDecimal amount, 
                         String type, String category, LocalDateTime createdAt, Long userId, 
                         LocalDate transactionDate, Long accountId) {
        this.transactionId = transactionId;
        this.transactionName = transactionName;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.createdAt = createdAt;
        this.transactionDate = transactionDate;
        this.userId = userId;
        this.accountId = accountId;
    }

    // Getters and Setters
    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getTransactionName() {
        return transactionName;
    }

    public void setTransactionName(String transactionName) {
        this.transactionName = transactionName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
}



