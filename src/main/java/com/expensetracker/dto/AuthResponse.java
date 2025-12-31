package com.expensetracker.dto;

public class AuthResponse {

    private boolean success;
    private String userName;
    private String token;
    private Long userId;
    private String errorMessage;

    public AuthResponse() {
    }

    public AuthResponse(boolean success, String userName, String token, Long userId, String errorMessage) {
        this.success = success;
        this.userName = userName;
        this.token = token;
        this.userId = userId;
        this.errorMessage = errorMessage;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
