
package com.application.auth_system.auth.service;

import java.time.Instant;
import java.util.Date;

import org.springframework.stereotype.Service;

import com.application.auth_system.storage.RevokedTokenStore;

import io.jsonwebtoken.Claims;

@Service
public class LogoutService {

    private final JwtService jwtService;
    private final RevokedTokenStore revokedTokenStore;

    public LogoutService(
            JwtService jwtService,
            RevokedTokenStore revokedTokenStore) {

        this.jwtService = jwtService;
        this.revokedTokenStore = revokedTokenStore;
    }

    public void logout(String token) {

        Claims claims = jwtService.extractClaims(token);

        String tokenId = claims.getId();

        Date expiration = claims.getExpiration();

        if (tokenId == null || expiration == null) {
            throw new IllegalArgumentException(
                    "Invalid token claims."
            );
        }

        revokedTokenStore.revoke(
                tokenId,
                expiration.toInstant()
        );
    }
}
