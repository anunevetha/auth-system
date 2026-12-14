package com.application.auth_system;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.application.auth_system.exception.CountryRestrictedException;
import com.application.auth_system.exception.GeoIpUnavailableException;
import com.application.auth_system.location.ClientIpResolver;
import com.application.auth_system.location.CountryAccessService;
import com.application.auth_system.location.GeoIpLookupService;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class CountryAccessServiceTest {

    @Mock
    private ClientIpResolver clientIpResolver;

    @Mock
    private GeoIpLookupService geoIpLookupService;

    @Mock
    private HttpServletRequest request;

    private CountryAccessService countryAccessService;

    private static final String PUBLIC_IP = "8.8.8.8";

    @BeforeEach
    void setUp() {
        // IN is restricted for these tests.
        // Private IPs are not allowed to bypass GeoIP lookup.
        countryAccessService = new CountryAccessService(
                clientIpResolver,
                geoIpLookupService,
                "IN",
                false
        );

        when(clientIpResolver.resolve(request)).thenReturn(PUBLIC_IP);
    }

    @Test
    void shouldAllowLoginFromAllowedCountry() {

        when(geoIpLookupService.findCountryCode(PUBLIC_IP))
                .thenReturn(Optional.of("US"));

        assertDoesNotThrow(() ->
                countryAccessService.validateLoginLocation(request)
        );
    }

    @Test
    void shouldRejectLoginFromRestrictedCountry() {

        when(geoIpLookupService.findCountryCode(PUBLIC_IP))
                .thenReturn(Optional.of("IN"));

        assertThrows(
                CountryRestrictedException.class,
                () -> countryAccessService.validateLoginLocation(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenCountryInformationIsUnavailable() {

        when(geoIpLookupService.findCountryCode(PUBLIC_IP))
                .thenReturn(Optional.empty());

        assertThrows(
                GeoIpUnavailableException.class,
                () -> countryAccessService.validateLoginLocation(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenGeoIpLookupFails() {

        when(geoIpLookupService.findCountryCode(PUBLIC_IP))
                .thenThrow(new GeoIpUnavailableException(
                        "Unable to determine country for client IP."
                ));

        assertThrows(
                GeoIpUnavailableException.class,
                () -> countryAccessService.validateLoginLocation(request)
        );
    }
}
