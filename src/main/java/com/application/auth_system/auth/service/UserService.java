package com.application.auth_system.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.application.auth_system.auth.dto.RegisterRequest;
import com.application.auth_system.auth.dto.RegisterResponse;
import com.application.auth_system.auth.model.User;
import com.application.auth_system.auth.model.UserRole;
import com.application.auth_system.storage.InMemoryUserStore;

@Service
public class UserService {

    private final InMemoryUserStore userStore;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public UserService(InMemoryUserStore userStore,
                       PasswordEncoder passwordEncoder,  OtpService otpService) {
        this.userStore = userStore;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
    }

    public RegisterResponse register(RegisterRequest request) {

    	UserRole role = request.getUserType();

    	if (role == null || role != UserRole.STANDARD_USER) {
    	    throw new IllegalArgumentException(
    	            "Public registration is allowed only for Standard Users."
    	    );
    	}

        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userStore.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (userStore.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                username,
                email,
                encodedPassword,
                request.getUserType()
        );

        userStore.save(user);
        otpService.generateAndSendOtp(user.getEmail());

        return new RegisterResponse(
                "Registration successful. OTP verification required.",
                user.getUsername(),
                user.getEmail(),
                user.getStatus()
        );
    }
}

