package com.application.auth_system.auth.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {

    private final UUID id;
    private final String username;
    private final String email;
    private final String password;
    private final UserRole role;
    private final UserStatus status;
    private final LocalDateTime createdAt;

    public User(String username, String email,
                String password, UserRole role) {

        this.id = UUID.randomUUID();
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = UserStatus.PENDING_VERIFICATION;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public User activate() {
        return new User(
            this.id,
            this.username,
            this.email,
            this.password,
            this.role,
            UserStatus.ACTIVE,
            this.createdAt
        );
    }

    private User(UUID id, String username, String email,
                 String password, UserRole role,
                 UserStatus status, LocalDateTime createdAt) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }
}
