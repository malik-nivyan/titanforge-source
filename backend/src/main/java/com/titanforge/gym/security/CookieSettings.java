package com.titanforge.gym.security;

import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "cookie")
public class CookieSettings {
    public final boolean secure;
    public final long accessSeconds, staffSeconds, memberSeconds, graceSeconds;
    public CookieSettings(@Value("${app.auth.cookies.secure:true}") boolean secure,
            @Value("${app.auth.access-seconds:600}") long accessSeconds,
            @Value("${app.auth.staff-session-seconds:28800}") long staffSeconds,
            @Value("${app.auth.member-session-seconds:604800}") long memberSeconds,
            @Value("${app.auth.refresh-grace-seconds:5}") long graceSeconds, Environment environment) {
        this.secure = secure;
        this.accessSeconds = accessSeconds;
        this.staffSeconds = staffSeconds;
        this.memberSeconds = memberSeconds;
        this.graceSeconds = graceSeconds;
        List<String> profiles = Arrays.asList(environment.getActiveProfiles());
        if (!secure && (!profiles.contains("cookie-local") || profiles.contains("prod"))) {
            throw new IllegalStateException("HTTP cookies require the explicit cookie-local profile and are forbidden in production.");
        }
        if (accessSeconds < 30 || accessSeconds > 3600 || staffSeconds < accessSeconds
                || memberSeconds < accessSeconds || graceSeconds < 0 || graceSeconds > 10) {
            throw new IllegalStateException("Invalid cookie session lifetime settings.");
        }
    }
    public static String context(String path) {
        return path.startsWith("/api/member-auth/") || path.startsWith("/api/member-gyms") || path.startsWith("/api/subscriptions")
                || path.startsWith("/api/intelligence") || path.startsWith("/api/favorites") || path.startsWith("/api/checkins") ? "member" : "staff";
    }
    public String base(String kind) { return "member".equals(kind) ? "/api/member-auth" : "/api/auth"; }
    public String name(String kind, String purpose) {
        String prefix = !secure ? "" : "refresh".equals(purpose) ? "__Secure-" : "__Host-";
        return prefix + "tf_" + kind + "_" + purpose;
    }
    public long lifetime(String kind) { return "member".equals(kind) ? memberSeconds : staffSeconds; }
    public String read(HttpServletRequest request, String kind, String purpose) {
        if (request.getCookies() == null) return null;
        String found = null;
        for (Cookie cookie : request.getCookies()) {
            if (name(kind, purpose).equals(cookie.getName())) {
                if (found != null) return null; // Fail closed on ambiguous duplicate cookies.
                found = cookie.getValue();
            }
        }
        return found;
    }
    public void write(HttpServletResponse response, String kind, String purpose, String value, long age) {
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(name(kind, purpose), value)
                .httpOnly(true).secure(secure).sameSite("staff".equals(kind) ? "Strict" : "Lax")
                .path("refresh".equals(purpose) ? base(kind) : "/").maxAge(age).build().toString());
    }
    public void clear(HttpServletResponse response, String kind) {
        for (String purpose : List.of("access", "refresh", "csrf")) write(response, kind, purpose, "", 0);
    }
    public boolean transportAllowed(HttpServletRequest request) {
        if (secure) return request.isSecure();
        String host = request.getServerName();
        String remote = request.getRemoteAddr();
        return Set.of("localhost", "127.0.0.1", "::1", "[::1]").contains(host)
                && Set.of("127.0.0.1", "::1", "0:0:0:0:0:0:0:1").contains(remote);
    }
}
