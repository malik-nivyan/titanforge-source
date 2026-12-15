package com.titanforge.gym.config;

import com.titanforge.gym.security.CookieSettings;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.*;
import static org.junit.jupiter.api.Assertions.*;

class CookieSettingsTest {
    @Test void productionCookiesHaveRequiredAttributesAndNoDomain() {
        var env = new MockEnvironment(); env.setActiveProfiles("prod");
        var settings = new CookieSettings(true, 600, 28800, 604800, 5, env);
        var response = new MockHttpServletResponse();
        settings.write(response, "staff", "access", "test-value", 600);
        settings.write(response, "member", "refresh", "test-value", 604800);
        var cookies = response.getHeaders("Set-Cookie");
        assertTrue(cookies.stream().allMatch(c -> c.contains("Secure") && c.contains("HttpOnly") && !c.contains("Domain=")));
        assertTrue(cookies.stream().anyMatch(c -> c.startsWith("__Host-tf_staff_access=") && c.contains("Path=/;") && c.contains("SameSite=Strict") && c.contains("Max-Age=600")));
        assertTrue(cookies.stream().anyMatch(c -> c.startsWith("__Secure-tf_member_refresh=") && c.contains("Path=/api/member-auth") && c.contains("SameSite=Lax")));
    }
    @Test void insecureCookiesRequireExplicitLocalProfileAndLoopback() {
        var env = new MockEnvironment(); env.setActiveProfiles("verification");
        assertThrows(IllegalStateException.class, () -> new CookieSettings(false, 600, 28800, 604800, 5, env));
        env.setActiveProfiles("cookie-local", "prod");
        assertThrows(IllegalStateException.class, () -> new CookieSettings(false, 600, 28800, 604800, 5, env));
        env.setActiveProfiles("verification", "cookie-local");
        var settings = new CookieSettings(false, 600, 28800, 604800, 5, env);
        var request = new MockHttpServletRequest();
        request.setServerName("localhost"); request.setRemoteAddr("127.0.0.1");
        assertTrue(settings.transportAllowed(request));
        request.setServerName("192.168.56.1");
        assertFalse(settings.transportAllowed(request));
    }
    @Test void memberGymPathsUseMemberContext(){assertEquals("member",CookieSettings.context("/api/member-gyms/me"));}
}
