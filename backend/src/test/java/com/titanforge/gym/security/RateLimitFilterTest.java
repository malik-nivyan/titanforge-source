package com.titanforge.gym.security;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitFilterTest {
    @Test
    void limitsLoginAttemptsByRemoteAddressAndReturnsRetryAfter() throws ServletException, IOException {
        RateLimitFilter filter = new RateLimitFilter(1, 1, 60_000, 100, "");
        filter.doFilter(loginRequest("192.0.2.10"), new MockHttpServletResponse(), new MockFilterChain());

        MockHttpServletResponse limited = new MockHttpServletResponse();
        filter.doFilter(loginRequest("192.0.2.10"), limited, new MockFilterChain());

        assertEquals(429, limited.getStatus());
        assertEquals("60", limited.getHeader("Retry-After"));
        assertTrue(limited.getContentType().startsWith("application/json"));
    }

    private static MockHttpServletRequest loginRequest(String remoteAddress) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.setServletPath("/api/auth/login");
        request.setRemoteAddr(remoteAddress);
        return request;
    }
}
