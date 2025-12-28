package com.expensetracker.dto;

public class AuthResponse {

    private boolean success;
    private String userName;
    private String errorMessage;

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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public AuthResponse(boolean success, String userName, String errorMessage) {
        this.success = success;
        this.userName = userName;
        this.errorMessage = errorMessage;
    }

}
