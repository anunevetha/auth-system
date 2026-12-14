
package com.application.auth_system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.application.auth_system.auth.model.User;
import com.application.auth_system.auth.model.UserRole;
import com.application.auth_system.storage.InMemoryUserStore;

@Configuration
public class AdminBootstrapConfig {

    @Value("${app.bootstrap-admin.username:}")
    private String username;

    @Value("${app.bootstrap-admin.email:}")
    private String email;

    @Value("${app.bootstrap-admin.password:}")
    private String password;

    @Bean
    CommandLineRunner createBootstrapAdmin(
            InMemoryUserStore userStore,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (username.isBlank()
                    || email.isBlank()
                    || password.isBlank()) {

                System.out.println(
                        "Bootstrap admin credentials not configured. Skipping."
                );
                return;
            }

            if (userStore.findByUsername(username).isPresent()
                    || userStore.findByEmail(email).isPresent()) {

                System.out.println(
                        "Bootstrap admin already exists. Skipping creation."
                );
                return;
            }

            String encodedPassword =
                    passwordEncoder.encode(password);

            User admin = new User(
                    username,
                    email,
                    encodedPassword,
                    UserRole.ADMINISTRATOR
            );

            User activeAdmin = admin.activate();

            userStore.save(activeAdmin);

            System.out.println(
                    "Bootstrap administrator created successfully."
            );
        };
    }
}
