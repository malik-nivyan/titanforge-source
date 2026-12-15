package com.titanforge.gym.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.*;

public class CookieAuthFilter extends OncePerRequestFilter {
    private final CookieSettings settings;
    private final CookieSessions sessions;
    private final JwtUtil jwt;
    public CookieAuthFilter(CookieSettings settings, CookieSessions sessions, JwtUtil jwt) {
        this.settings = settings; this.sessions = sessions; this.jwt = jwt;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        String kind = CookieSettings.context(request.getServletPath());
        String value = settings.read(request, kind, "access");
        // Cookie mode never falls back to Authorization, including when cookies are invalid.
        if (value != null) jwt.sessionClaims(value, kind).filter(claims -> sessions.valid(claims, kind)).ifPresent(claims -> {
            var authority = new SimpleGrantedAuthority("ROLE_" + claims.get("role", String.class).toUpperCase(Locale.ROOT));
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(claims.getSubject(), null, List.of(authority)));
        });
        chain.doFilter(request, response);
    }
}
