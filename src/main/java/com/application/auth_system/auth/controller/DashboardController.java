package com.application.auth_system.auth.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class DashboardController {

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, String>> dashboard(
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(Map.of(
                "message", "Welcome " + username
        ));
    }
}