package com.titanforge.gym.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.net.URI;
import java.util.*;

/** Enforces HTTPS or explicit loopback HTTP, plus Origin on unsafe cookie requests. */
public class CookieRequestGuard extends OncePerRequestFilter {
    private final CookieSettings settings;
    private final List<String> origins;
    public CookieRequestGuard(CookieSettings settings, List<String> origins) {
        this.settings = settings; this.origins = origins;
    }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getServletPath().startsWith("/api/") || "OPTIONS".equals(request.getMethod())
                || ("GET".equals(request.getMethod()) && "/api/health".equals(request.getServletPath()));
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        if (!settings.transportAllowed(request)) {
            reject(response, "Cookie authentication requires HTTPS or explicit loopback development.");
            return;
        }
        if (!Set.of("GET", "HEAD", "OPTIONS", "TRACE").contains(request.getMethod())) {
            String origin = request.getHeader("Origin");
            if (origin == null || (!origins.contains(origin) && !sameOrigin(request, origin))) {
                reject(response, "The request origin is not allowed.");
                return;
            }
        }
        chain.doFilter(request, response);
    }
    private boolean sameOrigin(HttpServletRequest request, String origin) {
        try {
            URI uri = URI.create(origin);
            int port = uri.getPort() == -1 ? ("https".equals(uri.getScheme()) ? 443 : 80) : uri.getPort();
            return uri.getHost() != null && uri.getUserInfo() == null && uri.getQuery() == null
                    && uri.getFragment() == null && uri.getPath().isEmpty()
                    && uri.getScheme().equalsIgnoreCase(request.getScheme())
                    && uri.getHost().equalsIgnoreCase(request.getServerName()) && port == request.getServerPort();
        } catch (IllegalArgumentException ex) { return false; }
    }
    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(403);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":403,\"message\":\"" + message + "\"}");
    }
}
