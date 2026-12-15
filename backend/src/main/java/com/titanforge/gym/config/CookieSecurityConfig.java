package com.titanforge.gym.config;

import com.titanforge.gym.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.cors.*;
import java.util.*;

@Configuration
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "cookie")
public class CookieSecurityConfig {
    @Bean public PasswordEncoder passwordEncoder() { return new com.titanforge.gym.security.BoundedBCryptPasswordEncoder(); }
    @Bean public CookieAuthFilter cookieAuthFilter(CookieSettings settings, CookieSessions sessions, JwtUtil jwt) {
        return new CookieAuthFilter(settings, sessions, jwt);
    }
    @Bean public FilterRegistrationBean<CookieAuthFilter> cookieAuthRegistration(CookieAuthFilter filter) {
        var registration = new FilterRegistrationBean<>(filter); registration.setEnabled(false); return registration;
    }
    @Bean public FilterRegistrationBean<RateLimitFilter> cookieRateLimitRegistration(RateLimitFilter filter) {
        var registration = new FilterRegistrationBean<>(filter); registration.setEnabled(false); return registration;
    }
    @Bean public SecurityFilterChain cookieFilterChain(HttpSecurity http, CookieSettings settings,
            ContextCsrfRepository csrf, CookieAuthFilter authentication, RateLimitFilter rateLimit,
            @Value("${app.web.spa-enabled:false}") boolean spaEnabled,
            @Value("${app.cors.allowed-origins:http://localhost:5173}") String origins) throws Exception {
        List<String> allowed = Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        if (allowed.stream().anyMatch(s -> s.contains("*"))) throw new IllegalStateException("Cookie CORS origins must be explicit.");
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(allowed);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "X-CSRF-TOKEN", "Idempotency-Key", "X-TitanForge-Gym-Id"));
        cors.setExposedHeaders(List.of("Retry-After", "X-TitanForge-Business", "X-TitanForge-Payments"));
        cors.setAllowCredentials(true);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        http.cors(c -> c.configurationSource(source))
                .csrf(c -> c.csrfTokenRepository(csrf)
                    // Restoring a signed access cookie on each request is not a fresh login.
                    // Actual login/logout renew CSRF explicitly in CookieAuthController.
                    .sessionAuthenticationStrategy(new org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> {
                    if(spaEnabled)a.requestMatchers(HttpMethod.GET, com.titanforge.gym.controller.SpaFrontendController.PUBLIC_PATHS).permitAll();
                    a
                    .requestMatchers(HttpMethod.GET, "/api/health", "/api/intelligence/availability").permitAll()
                    .requestMatchers("/api/intelligence/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/member-gyms/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/gym-tenancy/admin/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers("/api/gym-tenancy/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                    .requestMatchers("/api/staff/subscription-payments/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/auth/config", "/api/auth/csrf", "/api/member-auth/csrf").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/member-auth/login", "/api/member-auth/signup",
                            "/api/auth/refresh", "/api/member-auth/refresh", "/api/auth/logout", "/api/member-auth/logout").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/gyms/**", "/api/plans/**").permitAll()
                    .requestMatchers("/api/gyms/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers("/api/member-auth/me").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/subscriptions/**", "/api/checkins/**", "/api/favorites/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers(HttpMethod.GET, "/api/memberships/**", "/api/trainers/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                    .requestMatchers("/api/memberships/**", "/api/trainers/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers("/api/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                    .anyRequest().authenticated();})
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                    .accessDeniedHandler((request, response, failure) -> {
                        response.setStatus(403); response.setContentType("application/json");
                        String code = failure instanceof org.springframework.security.web.csrf.CsrfException ? "CSRF_INVALID" : "FORBIDDEN";
                        response.getWriter().write("{\"status\":403,\"code\":\"" + code
                                + "\",\"message\":\"The request was denied. Check your session and security token.\"}");
                    }))
                .addFilterBefore(new CookieRequestGuard(settings, allowed), CsrfFilter.class)
                .addFilterBefore(rateLimit, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(authentication, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
