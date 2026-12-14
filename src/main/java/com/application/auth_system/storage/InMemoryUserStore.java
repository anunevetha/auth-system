package com.application.auth_system.storage;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.application.auth_system.auth.model.User;

@Component
public class InMemoryUserStore {

    private final Map<String, User> usersByUsername =
            new ConcurrentHashMap<>();

    private final Map<String, User> usersByEmail =
            new ConcurrentHashMap<>();

    public synchronized User save(User user) {

        String username = user.getUsername().toLowerCase();
        String email = user.getEmail().toLowerCase();

        if (usersByUsername.containsKey(username)) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (usersByEmail.containsKey(email)) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        usersByUsername.put(username, user);
        usersByEmail.put(email, user);

        return user;
    }

    public Optional<User> findByUsername(String username) {

        return Optional.ofNullable(
                usersByUsername.get(username.toLowerCase()));
    }

    public Optional<User> findByEmail(String email) {

        return Optional.ofNullable(
                usersByEmail.get(email.toLowerCase()));
    }

    public synchronized void update(User user) {

        String username = user.getUsername().toLowerCase();
        String email = user.getEmail().toLowerCase();

        if (!usersByUsername.containsKey(username)
                || !usersByEmail.containsKey(email)) {
            throw new IllegalArgumentException(
                    "User does not exist");
        }

        usersByUsername.put(username, user);
        usersByEmail.put(email, user);
    }

    public int count() {
        return usersByUsername.size();
    }
}

