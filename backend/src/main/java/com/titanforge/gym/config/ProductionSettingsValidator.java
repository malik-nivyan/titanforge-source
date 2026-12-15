package com.titanforge.gym.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;
import java.net.URI;

import java.util.Arrays;

/** Fails closed when the production profile is missing secure connection settings. */
@Component
@Profile("prod")
public class ProductionSettingsValidator {
    private final String datasourceUrl;
    private final String allowedOrigins;
    private final Environment environment;

    public ProductionSettingsValidator(@Value("${spring.datasource.url}") String datasourceUrl,
                                      @Value("${app.cors.allowed-origins}") String allowedOrigins,
                                      Environment environment) {
        this.datasourceUrl = datasourceUrl;
        this.allowedOrigins = allowedOrigins;
        this.environment = environment;
    }

    @PostConstruct
    void validate() {
        if (Arrays.stream(environment.getActiveProfiles()).anyMatch(p -> p.equals("local") || p.equals("cookie-local"))) {
            throw new IllegalStateException("Do not activate local and prod profiles together.");
        }
        if (!datasourceUrl.matches("(?i).*[?&]sslMode=VERIFY_IDENTITY(?:&.*)?$")) {
            throw new IllegalStateException("Production MySQL URL must enable sslMode=VERIFY_IDENTITY.");
        }
        boolean hasInvalidOrigin = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim).anyMatch(origin -> !isHttpsOrigin(origin));
        if (hasInvalidOrigin || allowedOrigins.isBlank()) {
            throw new IllegalStateException("Production CORS origins must be explicit HTTPS origins.");
        }
    }

    private boolean isHttpsOrigin(String origin) {
        try {
            URI uri = URI.create(origin);
            return "https".equals(uri.getScheme()) && uri.getHost() != null
                    && uri.getRawUserInfo() == null && uri.getRawQuery() == null
                    && uri.getRawFragment() == null && uri.getRawPath().isEmpty();
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
