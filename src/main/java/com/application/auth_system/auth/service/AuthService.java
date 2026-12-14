
package com.application.auth_system.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.application.auth_system.auth.dto.LoginRequest;
import com.application.auth_system.auth.model.User;
import com.application.auth_system.auth.model.UserStatus;
import com.application.auth_system.storage.InMemoryUserStore;

@Service
public class AuthService {

    private final InMemoryUserStore userStore;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            InMemoryUserStore userStore,
            PasswordEncoder passwordEncoder) {
        this.userStore = userStore;
        this.passwordEncoder = passwordEncoder;
    }

    public User authenticate(LoginRequest request) {

        User user = userStore.findByUsername(request.getUsername())
                .orElseThrow(() ->
                    new IllegalArgumentException("Invalid username or password.")
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Account is not active. Please verify your email."
            );
        }

        return user;
    }
}
