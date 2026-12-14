package com.application.auth_system.auth.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.application.auth_system.auth.dto.LoginRequest;
import com.application.auth_system.auth.dto.LoginResponse;
import com.application.auth_system.auth.dto.OtpVerificationRequest;
import com.application.auth_system.auth.dto.OtpVerificationResponse;
import com.application.auth_system.auth.dto.RegisterRequest;
import com.application.auth_system.auth.dto.RegisterResponse;
import com.application.auth_system.auth.dto.ResendOtpRequest;
import com.application.auth_system.auth.model.User;
import com.application.auth_system.auth.service.AuthService;
import com.application.auth_system.auth.service.JwtService;
import com.application.auth_system.auth.service.LogoutService;
import com.application.auth_system.auth.service.OtpService;
import com.application.auth_system.auth.service.UserService;
import com.application.auth_system.location.CountryAccessService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    
    private final OtpService otpService;
    
    private final AuthService authService;
    
    private final JwtService jwtService;
    
    private final LogoutService logoutService;
    
    private final CountryAccessService countryAccessService;

    public AuthController(UserService userService, OtpService otpService, AuthService authService, JwtService jwtService,
    		LogoutService logoutService, CountryAccessService countryAccessService) {
        this.userService = userService;
        this.otpService = otpService;
        this.authService = authService;
        this.jwtService = jwtService;
        this.logoutService = logoutService;
        this.countryAccessService = countryAccessService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = userService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<OtpVerificationResponse> verifyOtp(
            @Valid @RequestBody OtpVerificationRequest request) {

        otpService.verifyOtp(request.getEmail(), request.getOtp());

        OtpVerificationResponse response = new OtpVerificationResponse(
                "Email verified successfully. Account activated.",
                request.getEmail(),
                "ACTIVE"
        );

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest) {

        // Validate country before checking credentials
        countryAccessService.validateLoginLocation(servletRequest);

        // Keep your existing login implementation below this line
        User user = authService.authenticate(request);

        String token = jwtService.generateToken(user);

        LoginResponse response = new LoginResponse(
                "Login successful."+ user.getUsername(),
                user.getUsername(),
                user.getRole().name(),
                token,
                "Bearer"
        );

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {

        String token = authorizationHeader.substring(7);

        logoutService.logout(token);

        return ResponseEntity.ok(Map.of(
                "message", "Logged out successfully."
        ));
    }

	@PostMapping("/resend-otp")
	public ResponseEntity<Map<String, String>> resendOtp(
	        @Valid @RequestBody ResendOtpRequest request) {
	
	    otpService.resendOtp(request.getEmail());
	
	    return ResponseEntity.ok(
	            Map.of(
	                    "message",
	                    "A new OTP has been generated successfully."
	            )
	    );
	}

}
