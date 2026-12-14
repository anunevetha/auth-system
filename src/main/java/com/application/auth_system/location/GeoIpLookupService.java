
package com.application.auth_system.location;

import java.net.InetAddress;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.application.auth_system.exception.GeoIpUnavailableException;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.AddressNotFoundException;

@Service
public class GeoIpLookupService {

    private final DatabaseReader databaseReader;

    public GeoIpLookupService(DatabaseReader databaseReader) {
        this.databaseReader = databaseReader;
    }

    public Optional<String> findCountryCode(String ipAddress) {

        try {
            InetAddress address = InetAddress.getByName(ipAddress);

            String countryCode = databaseReader
                    .country(address)
                    .country()
                    .isoCode();

            return Optional.ofNullable(countryCode);

        } catch (AddressNotFoundException exception) {
            return Optional.empty();

        }  catch (Exception exception) {
            throw new GeoIpUnavailableException(
                    "Unable to determine country for client IP."
            );
        }
    }
}
