package com.titanforge.gym.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {
    @Test
    void requiresStrongSecretAndAcceptsOnlyExpectedRoles() {
        JwtUtil jwt = new JwtUtil();
        ReflectionTestUtils.setField(jwt, "secret", "0123456789abcdef0123456789abcdef");
        ReflectionTestUtils.setField(jwt, "expirationMs", 60_000L);
        jwt.validateConfiguration();

        assertTrue(jwt.isValid(jwt.generateToken("staff", "Staff")));
        assertFalse(jwt.isValid(jwt.generateToken("unexpected", "SUPERUSER")));
        assertFalse(jwt.isValid("not-a-token"));
    }

    @Test
    void rejectsWeakSigningSecrets() {
        JwtUtil jwt = new JwtUtil();
        ReflectionTestUtils.setField(jwt, "secret", "too-short");
        ReflectionTestUtils.setField(jwt, "expirationMs", 60_000L);

        assertThrows(IllegalStateException.class, jwt::validateConfiguration);
    }
}
