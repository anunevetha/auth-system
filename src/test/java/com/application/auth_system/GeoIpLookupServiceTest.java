package com.application.auth_system;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.InetAddress;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.application.auth_system.exception.GeoIpUnavailableException;
import com.application.auth_system.location.GeoIpLookupService;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.AddressNotFoundException;
import com.maxmind.geoip2.model.CountryResponse;
import com.maxmind.geoip2.record.Country;

@ExtendWith(MockitoExtension.class)
class GeoIpLookupServiceTest {

    @Mock
    private DatabaseReader databaseReader;

    @Mock
    private CountryResponse countryResponse;

    @Mock
    private Country country;

    private GeoIpLookupService geoIpLookupService;

    private static final String PUBLIC_IP = "8.8.8.8";

    @BeforeEach
    void setUp() {
        geoIpLookupService = new GeoIpLookupService(databaseReader);
    }

    @Test
    void shouldReturnCountryCodeWhenCountryIsFound() throws Exception {
        when(databaseReader.country(any(InetAddress.class)))
                .thenReturn(countryResponse);

        when(countryResponse.country()).thenReturn(country);
        when(country.isoCode()).thenReturn("US");

        Optional<String> result =
                geoIpLookupService.findCountryCode(PUBLIC_IP);

        assertEquals(Optional.of("US"), result);
    }

    @Test
    void shouldReturnEmptyWhenCountryCodeIsMissing() throws Exception {
        when(databaseReader.country(any(InetAddress.class)))
                .thenReturn(countryResponse);

        when(countryResponse.country()).thenReturn(country);
        when(country.isoCode()).thenReturn(null);

        Optional<String> result =
                geoIpLookupService.findCountryCode(PUBLIC_IP);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenIpAddressIsNotFound() throws Exception {
        when(databaseReader.country(any(InetAddress.class)))
                .thenThrow(new AddressNotFoundException(
                        "IP address not found."));

        Optional<String> result =
                geoIpLookupService.findCountryCode(PUBLIC_IP);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowGeoIpUnavailableExceptionWhenDatabaseFails()
            throws Exception {

        when(databaseReader.country(any(InetAddress.class)))
                .thenThrow(new IOException("Database unavailable"));

        assertThrows(
                GeoIpUnavailableException.class,
                () -> geoIpLookupService.findCountryCode(PUBLIC_IP));
    }

    @Test
    void shouldThrowGeoIpUnavailableExceptionForInvalidIp() {
        assertThrows(
                GeoIpUnavailableException.class,
                () -> geoIpLookupService.findCountryCode(
                        "999.999.999.999"));
    }
}
