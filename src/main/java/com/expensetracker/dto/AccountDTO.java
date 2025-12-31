package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountDTO {
    private Long accountId;
    private String accountName;
    private String accountType;
    private String bankName;
    private String currency;
    private BigDecimal openingBalance;
    private BigDecimal currentBalance;
    private Boolean isDefault;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private Long userId;

    public AccountDTO() {
    }

    public AccountDTO(Long accountId, String accountName, String accountType, String bankName,
                     String currency, BigDecimal openingBalance, BigDecimal currentBalance,
                     Boolean isDefault, Boolean isActive, LocalDateTime createdAt, Long userId) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.accountType = accountType;
        this.bankName = bankName;
        this.currency = currency;
        this.openingBalance = openingBalance;
        this.currentBalance = currentBalance;
        this.isDefault = isDefault;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.userId = userId;
    }

    // Getters and Setters
    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

