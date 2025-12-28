package com.expensetracker.dto;

import java.time.LocalDateTime;

public class UserDTO {
    private Long userId;
    private String userName;
    private LocalDateTime createDate;
    private Boolean active;
    private String email;
    private String fullName;

    public UserDTO(Long userId, String userName, LocalDateTime createDate, Boolean active, String fullName, String email) {
        this.userId = userId;
        this.userName = userName;
        this.createDate = createDate;
        this.active = active;
        this.fullName = fullName;
        this.email = email;
    }

    // Getters
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public LocalDateTime getCreateDate() { return createDate; }
    public Boolean getActive() { return active; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
}
