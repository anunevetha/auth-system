package com.application.auth_system.auth.dto;

public class OtpVerificationResponse {

    private final String message;
    private final String email;
    private final String status;

    public OtpVerificationResponse(
            String message,
            String email,
            String status) {
        this.message = message;
        this.email = email;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public String getEmail() {
        return email;
    }

    public String getStatus() {
        return status;
    }
}