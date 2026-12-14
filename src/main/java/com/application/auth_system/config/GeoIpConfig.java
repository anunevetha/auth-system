
package com.application.auth_system.config;

import java.io.File;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.maxmind.geoip2.DatabaseReader;

@Configuration
public class GeoIpConfig {

    @Bean(destroyMethod = "close")
    public DatabaseReader databaseReader(
            @Value("${app.geoip.database-path}") String databasePath) {

        File databaseFile = new File(databasePath);

        if (!databaseFile.exists() || !databaseFile.isFile()) {
            throw new IllegalStateException(
                    "GeoIP database not found: " + databasePath
            );
        }

        try {
            return new DatabaseReader.Builder(databaseFile).build();
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to load GeoIP database.",
                    exception
            );
        }
    }
}
