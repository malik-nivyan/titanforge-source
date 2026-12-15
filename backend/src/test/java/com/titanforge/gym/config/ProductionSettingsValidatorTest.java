package com.titanforge.gym.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class ProductionSettingsValidatorTest {
    @Test
    void secureProductionSettingsAreAccepted() {
        var environment = new MockEnvironment();
        environment.setActiveProfiles("prod");
        assertDoesNotThrow(() -> new ProductionSettingsValidator(
                "jdbc:mysql://db.example.invalid/gym?sslMode=VERIFY_IDENTITY",
                "https://gym.example.invalid", environment).validate());
    }

    @Test
    void localProductionCombinationAndInvalidOriginsAreRejected() {
        var environment = new MockEnvironment();
        environment.setActiveProfiles("local", "prod");
        assertThrows(IllegalStateException.class, () -> new ProductionSettingsValidator(
                "jdbc:mysql://db.example.invalid/gym?sslMode=VERIFY_IDENTITY",
                "https://gym.example.invalid", environment).validate());
        environment.setActiveProfiles("prod");
        for (String origin : new String[]{"http://gym.example.invalid", "https://", "https://gym.example.invalid/path", "*"}) {
            assertThrows(IllegalStateException.class, () -> new ProductionSettingsValidator(
                    "jdbc:mysql://db.example.invalid/gym?sslMode=VERIFY_IDENTITY", origin, environment).validate());
        }
        assertThrows(IllegalStateException.class, () -> new ProductionSettingsValidator(
                "jdbc:mysql://db.example.invalid/gym?sslMode=DISABLED",
                "https://gym.example.invalid", environment).validate());
    }
}
