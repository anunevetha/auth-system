
package com.application.auth_system.location;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class ClientIpResolver {

    private final Set<String> trustedProxyIps;

    public ClientIpResolver(
            @Value("${app.geoip.trusted-proxy-ips:}")
            String trustedProxyConfiguration) {

        if (trustedProxyConfiguration == null
                || trustedProxyConfiguration.isBlank()) {

            this.trustedProxyIps = Set.of();

        } else {
            this.trustedProxyIps = Arrays.stream(
                    trustedProxyConfiguration.split(",")
            )
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .collect(Collectors.toUnmodifiableSet());
        }
    }

    public String resolve(HttpServletRequest request) {

        String remoteAddress = request.getRemoteAddr();

        if (remoteAddress == null || remoteAddress.isBlank()) {
            throw new IllegalArgumentException(
                    "Unable to identify client IP address."
            );
        }

        if (!trustedProxyIps.contains(remoteAddress)) {
            return remoteAddress;
        }

        String forwardedFor =
                request.getHeader("X-Forwarded-For");

        if (forwardedFor == null || forwardedFor.isBlank()) {
            return remoteAddress;
        }

        String clientIp = forwardedFor.split(",")[0].trim();

        if (clientIp.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid forwarded client IP."
            );
        }

        return clientIp;
    }
}
