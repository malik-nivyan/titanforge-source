package com.titanforge.gym.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class LegacyRollbackTest {
    @Test void rollbackCanRequireFreshAuthenticationAndRejectsCookieTokens() throws Exception {
        JwtUtil jwt = new JwtUtil();
        ReflectionTestUtils.setField(jwt, "secret", UUID.randomUUID().toString() + UUID.randomUUID());
        ReflectionTestUtils.setField(jwt, "expirationMs", 60000L);
        jwt.validateConfiguration();
        String legacy = jwt.generateToken("fixture", "Staff");
        assertTrue(authenticates(new JwtAuthFilter(jwt, 0), legacy));
        assertFalse(authenticates(new JwtAuthFilter(jwt, System.currentTimeMillis() + 60000), legacy));
        String cookie = jwt.generateSessionToken("fixture", "Staff", "staff", UUID.randomUUID().toString(), 600);
        assertFalse(authenticates(new JwtAuthFilter(jwt, 0), cookie));
    }
    private boolean authenticates(JwtAuthFilter filter, String token) throws Exception {
        SecurityContextHolder.clearContext();
        try {
            var request = new MockHttpServletRequest("GET", "/api/members");
            request.addHeader("Authorization", "Bearer " + token);
            filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
            return SecurityContextHolder.getContext().getAuthentication() != null;
        } finally { SecurityContextHolder.clearContext(); }
    }
}
