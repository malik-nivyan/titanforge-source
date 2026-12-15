package com.titanforge.gym.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Bounded, per-process throttling for public authentication routes. */
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final int loginLimit;
    private final int signupLimit;
    private final long windowMs;
    private final int maxClients;
    private final Set<String> trustedProxies;
    private final Map<String, Window> windows = new LinkedHashMap<>();

    public RateLimitFilter(
            @Value("${app.security.rate-limit.login:10}") int loginLimit,
            @Value("${app.security.rate-limit.signup:5}") int signupLimit,
            @Value("${app.security.rate-limit.window-ms:60000}") long windowMs,
            @Value("${app.security.rate-limit.max-clients:10000}") int maxClients,
            @Value("${app.security.trusted-proxy-addresses:}") String trustedProxyAddresses) {
        if (loginLimit < 1 || signupLimit < 1 || windowMs < 1000 || maxClients < 1) {
            throw new IllegalArgumentException("Authentication rate limit settings must be positive.");
        }
        this.loginLimit = loginLimit;
        this.signupLimit = signupLimit;
        this.windowMs = windowMs;
        this.maxClients = maxClients;
        this.trustedProxies = Arrays.stream(trustedProxyAddresses.split(","))
                .map(String::trim).filter(value -> !value.isEmpty()).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) return true;
        String path = request.getServletPath();
        return !"/api/auth/login".equals(path)
                && !"/api/member-auth/login".equals(path)
                && !"/api/member-auth/signup".equals(path)
                && !"/api/auth/refresh".equals(path)
                && !"/api/member-auth/refresh".equals(path);
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String path = request.getServletPath();
        int limit = path.endsWith("/signup") ? signupLimit : loginLimit;
        String clientIp = clientAddress(request);
        long now = System.currentTimeMillis();
        long retryAfterSeconds;
        boolean allowed;

        synchronized (windows) {
            Iterator<Map.Entry<String, Window>> iterator = windows.entrySet().iterator();
            while (iterator.hasNext()) {
                if (now - iterator.next().getValue().startedAt >= windowMs) iterator.remove();
            }
            String key = path + "|" + clientIp;
            Window window = windows.get(key);
            if (window == null || now - window.startedAt >= windowMs) {
                if (windows.size() >= maxClients) windows.remove(windows.keySet().iterator().next());
                window = new Window(now);
                windows.put(key, window);
            }
            if (window.requests >= limit) {
                retryAfterSeconds = Math.max(1, (window.startedAt + windowMs - now + 999) / 1000);
                allowed = false;
            } else {
                window.requests++;
                retryAfterSeconds = 0;
                allowed = true;
            }
        }

        if (allowed) {
            chain.doFilter(request, response);
            return;
        }

        response.setStatus(429);
        response.setHeader("Retry-After", Long.toString(retryAfterSeconds));
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":429,\"message\":\"Too many attempts. Please try again later.\"}");
    }

    private String clientAddress(HttpServletRequest request) {
        String remoteAddress = request.getRemoteAddr();
        if (trustedProxies.contains(remoteAddress)) {
            String forwardedFor = request.getHeader("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) return forwardedFor.split(",")[0].trim();
        }
        return remoteAddress == null ? "unknown" : remoteAddress;
    }

    private static final class Window {
        private final long startedAt;
        private int requests;
        private Window(long startedAt) { this.startedAt = startedAt; }
    }
}
