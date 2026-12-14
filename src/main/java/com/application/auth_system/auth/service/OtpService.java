package com.application.auth_system.auth.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.application.auth_system.auth.model.OtpChallenge;
import com.application.auth_system.auth.model.User;
import com.application.auth_system.auth.model.UserStatus;
import com.application.auth_system.storage.InMemoryOtpStore;
import com.application.auth_system.storage.InMemoryUserStore;

@Service
public class OtpService {

    private static final int OTP_EXPIRY_MINUTES = 5;

    private final InMemoryOtpStore otpStore;
    private final PasswordEncoder passwordEncoder;
    private final InMemoryUserStore userStore;
    private final SecureRandom secureRandom = new SecureRandom();
    
    private static final int OTP_RESEND_COOLDOWN_SECONDS = 60;

    private final ConcurrentHashMap<String, LocalDateTime> lastOtpSentAt =
            new ConcurrentHashMap<>();

    public OtpService(
            InMemoryOtpStore otpStore,
            PasswordEncoder passwordEncoder, InMemoryUserStore userStore) {
        this.otpStore = otpStore;
        this.passwordEncoder = passwordEncoder;
        this.userStore = userStore;
    }

    public void generateAndSendOtp(String email) {

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        String otpHash = passwordEncoder.encode(otp);

        OtpChallenge challenge = new OtpChallenge(
                email,
                otpHash,
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES),
                0
        );

        otpStore.save(challenge);

        // Development only. Never log OTPs in production.
        System.out.println("OTP for " + email + " : " + otp);
    }
    

	public synchronized void verifyOtp(String email, String otp) {
	
	    OtpChallenge challenge = otpStore.findByEmail(email)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "OTP not found. Please register again."
	                    )
	            );
	
	    if (challenge.isExpired()) {
	        otpStore.deleteByEmail(email);
	
	        throw new IllegalArgumentException(
	                "OTP has expired. Please request a new OTP."
	        );
	    }
	
	    if (challenge.hasReachedMaxAttempts()) {
	        otpStore.deleteByEmail(email);
	
	        throw new IllegalArgumentException(
	                "Maximum OTP attempts exceeded."
	        );
	    }
	
	    if (!passwordEncoder.matches(otp, challenge.getOtpHash())) {
	
	        OtpChallenge updatedChallenge = challenge.incrementAttempts();
	
	        if (updatedChallenge.hasReachedMaxAttempts()) {
	            otpStore.deleteByEmail(email);
	
	            throw new IllegalArgumentException(
	                    "Maximum OTP attempts exceeded."
	            );
	        }
	
	        otpStore.update(updatedChallenge);
	
	        throw new IllegalArgumentException("Invalid OTP.");
	    }
	
	    User user = userStore.findByEmail(email)
	            .orElseThrow(() ->
	                    new IllegalArgumentException("User not found.")
	            );
	
	    if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
	        otpStore.deleteByEmail(email);
	
	        throw new IllegalArgumentException(
	                "User is not pending verification."
	        );
	    }
	
	    User activatedUser = user.activate();
	
	    userStore.update(activatedUser);
	
	    otpStore.deleteByEmail(email);
	}


public synchronized void resendOtp(String email) {

    String normalizedEmail = email.toLowerCase(Locale.ROOT);

    User user = userStore.findByEmail(normalizedEmail)
            .orElseThrow(() ->
                    new IllegalArgumentException("User not found.")
            );

    if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
        throw new IllegalArgumentException(
                "OTP can only be resent to pending users."
        );
    }

    LocalDateTime lastSentAt = lastOtpSentAt.get(normalizedEmail);

    if (lastSentAt != null) {

        LocalDateTime nextAllowedTime =
                lastSentAt.plusSeconds(OTP_RESEND_COOLDOWN_SECONDS);

        if (LocalDateTime.now().isBefore(nextAllowedTime)) {
            throw new IllegalArgumentException(
                    "Please wait 60 seconds before requesting another OTP."
            );
        }
    }

    generateAndSendOtp(normalizedEmail);
}


}

