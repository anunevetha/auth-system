package com.application.auth_system.auth.dto;

import com.application.auth_system.auth.model.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 8, max = 50,
          message = "Username must be between 8 and 50 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @jakarta.validation.constraints.Email(message = "Invalid email format")
    @Pattern(
        regexp = "^(?=.*@)(?=.*_).+$",
        message = "Email must contain @ and an underscore")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 12,
          message = "Password must be between 8 and 12 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s])\\S+$",
        message = "Password must contain uppercase, lowercase, number and special character"
    )
    private String password;

    private UserRole userType;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getUserType() {
        return userType;
    }

    public void setUserType(UserRole userType) {
        this.userType = userType;
    }
}
