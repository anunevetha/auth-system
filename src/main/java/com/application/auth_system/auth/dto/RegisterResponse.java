package com.application.auth_system.auth.dto;

import com.application.auth_system.auth.model.UserStatus;

public class RegisterResponse {

    private final String message;
    private final String username;
    private final String email;
    private final UserStatus status;

    public RegisterResponse(String message, String username,
                            String email, UserStatus status) {
        this.message = message;
        this.username = username;
        this.email = email;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getStatus() {
        return status;
    }
}
