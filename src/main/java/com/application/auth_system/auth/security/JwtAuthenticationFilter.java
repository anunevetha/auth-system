
package com.application.auth_system.auth.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.application.auth_system.auth.model.User;
import com.application.auth_system.auth.model.UserStatus;
import com.application.auth_system.auth.service.JwtService;
import com.application.auth_system.storage.InMemoryUserStore;
import com.application.auth_system.storage.RevokedTokenStore;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final InMemoryUserStore userStore;
    private final RevokedTokenStore revokedTokenStore;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            InMemoryUserStore userStore, RevokedTokenStore revokedTokenStore) {

        this.jwtService = jwtService;
        this.userStore = userStore;
        this.revokedTokenStore = revokedTokenStore;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        Claims claims = jwtService.extractClaims(token);
        String tokenId = claims.getId();

        if (tokenId == null || revokedTokenStore.isRevoked(tokenId)) {
            filterChain.doFilter(request, response);
            return;
        }

        String username = claims.getSubject();
        String tokenRole = claims.get("role", String.class);

        User user = userStore.findByUsername(username).orElse(null);

        if (user == null
                || user.getStatus() != UserStatus.ACTIVE
                || tokenRole == null
                || !user.getRole().name().equals(tokenRole)) {

            filterChain.doFilter(request, response);
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + user.getRole().name()
                                )
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
