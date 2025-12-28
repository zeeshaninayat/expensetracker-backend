package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDTO {
    private Long transactionId;
    private String transactionName;
    private BigDecimal amount;
    private String type;
    private String category;
    private LocalDateTime createdAt;
    private Long userId;

    public TransactionDTO() {
    }

    public TransactionDTO(Long transactionId, String transactionName, BigDecimal amount, 
                         String type, String category, LocalDateTime createdAt, Long userId) {
        this.transactionId = transactionId;
        this.transactionName = transactionName;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.createdAt = createdAt;
        this.userId = userId;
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
}

