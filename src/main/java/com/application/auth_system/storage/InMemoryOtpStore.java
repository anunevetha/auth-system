package com.application.auth_system.storage;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.application.auth_system.auth.model.OtpChallenge;

@Component
public class InMemoryOtpStore {

    private final ConcurrentHashMap<String, OtpChallenge> otpChallenges =
            new ConcurrentHashMap<>();

    public void save(OtpChallenge challenge) {
        otpChallenges.put(
                challenge.getEmail().toLowerCase(),
                challenge
        );
    }

    public Optional<OtpChallenge> findByEmail(String email) {
        return Optional.ofNullable(
                otpChallenges.get(email.toLowerCase())
        );
    }

    public void deleteByEmail(String email) {
        otpChallenges.remove(email.toLowerCase());
    }

    public void update(OtpChallenge challenge) {
        save(challenge);
    }
}