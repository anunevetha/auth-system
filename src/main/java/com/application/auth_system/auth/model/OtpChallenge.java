
package com.application.auth_system.auth.model;

import java.time.LocalDateTime;

public class OtpChallenge {

    private final String email;
    private final String otpHash;
    private final LocalDateTime expiresAt;
    private final int attempts;

    public OtpChallenge(
            String email,
            String otpHash,
            LocalDateTime expiresAt,
            int attempts) {

        this.email = email;
        this.otpHash = otpHash;
        this.expiresAt = expiresAt;
        this.attempts = attempts;
    }

    public String getEmail() {
        return email;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public boolean isExpired() {
        return !LocalDateTime.now().isBefore(expiresAt);
    }

    public boolean hasReachedMaxAttempts() {
        return attempts >= 5;
    }

    public OtpChallenge incrementAttempts() {
        return new OtpChallenge(
                email,
                otpHash,
                expiresAt,
                attempts + 1
        );
    }
}
