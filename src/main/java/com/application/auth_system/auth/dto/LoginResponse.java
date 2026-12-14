
package com.application.auth_system.auth.dto;

public class LoginResponse {

    private final String message;
    private final String username;
    private final String role;
    private final String accessToken;
    private final String tokenType;

    public LoginResponse(
            String message,
            String username,
            String role,
            String accessToken,
            String tokenType) {

        this.message = message;
        this.username = username;
        this.role = role;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
    }

    public String getMessage() {
        return message;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }
}
