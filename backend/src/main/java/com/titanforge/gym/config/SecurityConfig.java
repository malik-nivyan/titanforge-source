package com.titanforge.gym.config;

import com.titanforge.gym.security.JwtAuthFilter;
import com.titanforge.gym.security.RateLimitFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "legacy", matchIfMissing = true)
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RateLimitFilter rateLimitFilter;
    private final List<String> allowedOrigins;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          RateLimitFilter rateLimitFilter,
                          @Value("${app.cors.allowed-origins:http://localhost:5173}") String allowedOrigins) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.rateLimitFilter = rateLimitFilter;
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim).filter(origin -> !origin.isEmpty()).toList();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new com.titanforge.gym.security.BoundedBCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, @Value("${app.web.spa-enabled:false}") boolean spaEnabled) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                    if(spaEnabled)auth.requestMatchers(org.springframework.http.HttpMethod.GET, com.titanforge.gym.controller.SpaFrontendController.PUBLIC_PATHS).permitAll();
                    auth
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/health", "/api/intelligence/availability").permitAll()
                    .requestMatchers("/api/intelligence/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/member-gyms/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/gym-tenancy/admin/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers("/api/gym-tenancy/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                    .requestMatchers("/api/staff/subscription-payments/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/auth/config").permitAll()
                    .requestMatchers("/api/auth/login", "/api/member-auth/login", "/api/member-auth/signup").permitAll()
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/gyms/**").permitAll()
                    .requestMatchers("/api/gyms/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/plans/**").permitAll()
                    .requestMatchers("/api/subscriptions/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/checkins/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers("/api/favorites/**").hasAuthority("ROLE_MEMBER")
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/memberships/**", "/api/trainers/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                    .requestMatchers("/api/memberships/**", "/api/trainers/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers("/api/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                .anyRequest().authenticated();
            })
            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(new HttpStatusEntryPoint(org.springframework.http.HttpStatus.UNAUTHORIZED))
                    .accessDeniedHandler((request, response, failure) -> {
                        // sendError triggers a second /error dispatch with a cleared security context.
                        response.setStatus(403);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"status\":403,\"message\":\"You do not have permission to perform this action.\"}");
                    }))
            .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(RateLimitFilter filter) {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration(JwtAuthFilter filter) {
        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Idempotency-Key", "X-TitanForge-Gym-Id"));
        config.setExposedHeaders(List.of("X-TitanForge-Business", "X-TitanForge-Payments"));
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
