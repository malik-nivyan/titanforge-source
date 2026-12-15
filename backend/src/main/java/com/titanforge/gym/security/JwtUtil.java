package com.titanforge.gym.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.Optional;

@Component
public class JwtUtil {
    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "STAFF", "MEMBER");

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey signingKey;

    @PostConstruct
    void validateConfiguration() {
        byte[] secretBytes = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("TITANFORGE_JWT_SECRET must contain at least 32 UTF-8 bytes.");
        }
        if (expirationMs <= 0) {
            throw new IllegalStateException("JWT expiration must be a positive number of milliseconds.");
        }
        signingKey = Keys.hmacShaKeyFor(secretBytes);
    }

    public String generateToken(String username, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public String generateSessionToken(String username, String role, String kind, String sessionId, long lifetimeSeconds) {
        Date now = new Date();
        return Jwts.builder().issuer("titanforge").subject(username).claim("role", role)
                .claim("context", kind).claim("sid", sessionId).audience().add("titanforge-" + kind).and()
                .issuedAt(now).expiration(new Date(now.getTime() + lifetimeSeconds * 1000))
                .signWith(signingKey).compact();
    }

    public Optional<Claims> sessionClaims(String token, String kind) {
        return validClaims(token).filter(claims -> "titanforge".equals(claims.getIssuer())
                && kind.equals(claims.get("context", String.class))
                && claims.getAudience() != null && claims.getAudience().contains("titanforge-" + kind)
                && claims.get("sid", String.class) != null
                && ("member".equals(kind) ? "MEMBER".equalsIgnoreCase(claims.get("role", String.class))
                    : Set.of("ADMIN", "STAFF").contains(claims.get("role", String.class).toUpperCase(Locale.ROOT))));
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return (String) parseClaims(token).get("role");
    }

    public boolean isValid(String token) {
        return validClaims(token).isPresent();
    }

    // Parse and validate once per request, avoiding expiry races between repeated parses.
    public Optional<Claims> validClaims(String token) {
        try {
            Claims claims = parseClaims(token);
            String role = claims.get("role", String.class);
            boolean valid = claims.getSubject() != null && !claims.getSubject().isBlank()
                    && role != null && ALLOWED_ROLES.contains(role.toUpperCase(Locale.ROOT))
                    && claims.getExpiration() != null && claims.getExpiration().after(new Date());
            return valid ? Optional.of(claims) : Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(signingKey).build()
                .parseSignedClaims(token).getPayload();
    }
}
