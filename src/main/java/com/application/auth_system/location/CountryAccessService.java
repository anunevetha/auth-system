
package com.application.auth_system.location;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.application.auth_system.exception.CountryRestrictedException;
import com.application.auth_system.exception.GeoIpUnavailableException;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class CountryAccessService {

    private final ClientIpResolver clientIpResolver;
    private final GeoIpLookupService geoIpLookupService;
    private final Set<String> blockedCountries;
    private final boolean allowPrivateIps;

    public CountryAccessService(
            ClientIpResolver clientIpResolver,
            GeoIpLookupService geoIpLookupService,
            @Value("${app.geoip.blocked-countries:}")
            String blockedCountries,
            @Value("${app.geoip.allow-private-ips:false}")
            boolean allowPrivateIps) {

        this.clientIpResolver = clientIpResolver;
        this.geoIpLookupService = geoIpLookupService;
        this.allowPrivateIps = allowPrivateIps;

        if (blockedCountries == null || blockedCountries.isBlank()) {
            this.blockedCountries = Set.of();
        } else {
            this.blockedCountries = Arrays.stream(
                    blockedCountries.split(",")
            )
            .map(String::trim)
            .map(String::toUpperCase)
            .filter(value -> !value.isBlank())
            .collect(Collectors.toUnmodifiableSet());
        }
    }

    public void validateLoginLocation(HttpServletRequest request) {

        String clientIp = clientIpResolver.resolve(request);

        try {
            InetAddress address = InetAddress.getByName(clientIp);

            boolean privateOrLocal =
                    address.isAnyLocalAddress()
                    || address.isLoopbackAddress()
                    || address.isLinkLocalAddress()
                    || address.isSiteLocalAddress();

            if (privateOrLocal && allowPrivateIps) {
                return;
            }

        } catch (Exception exception) {
            throw new GeoIpUnavailableException(
                    "Unable to validate client IP address."
            );
        }

        String countryCode = geoIpLookupService
                .findCountryCode(clientIp)
                .orElseThrow(() ->
                        new GeoIpUnavailableException(
                                "Country information is unavailable for this IP."
                        )
                );

        if (blockedCountries.contains(countryCode.toUpperCase())) {
            throw new CountryRestrictedException(
                    "Login is not permitted from your country."
            );
        }
    }
}
