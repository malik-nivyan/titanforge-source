package com.titanforge.gym.security;

import com.titanforge.gym.repository.*;
import io.jsonwebtoken.Claims;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.sql.*;
import java.time.*;
import java.util.*;

/** JDBC intentionally avoids adding entities to the legacy Hibernate schema mapping. */
@Service
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "cookie")
public class CookieSessions {
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transactions;
    private final CookieSettings settings;
    private final SessionSecrets secrets;
    private final JwtUtil jwt;
    private final UserRepository users;
    private final PlatformMemberRepository members;
    public record Grant(String access, String refresh, long accessAge, long refreshAge) {
        @Override public String toString() { return "Session grant [redacted]"; }
    }
    private record Session(String id, String kind, String subject, String role, Instant expiry, boolean revoked) {}
    private record Refresh(String hash, String session, Instant used, String replacement) {}

    public CookieSessions(JdbcTemplate jdbc, PlatformTransactionManager manager, CookieSettings settings,
                          SessionSecrets secrets, JwtUtil jwt, UserRepository users, PlatformMemberRepository members) {
        this.jdbc = jdbc; this.transactions = new TransactionTemplate(manager); this.settings = settings;
        this.secrets = secrets; this.jwt = jwt; this.users = users; this.members = members;
    }
    public Grant create(String kind, String subject, String role) {
        return transactions.execute(status -> {
            Instant now = Instant.now();
            Session session = new Session(UUID.randomUUID().toString(), kind, subject, role,
                    now.plusSeconds(settings.lifetime(kind)), false);
            jdbc.update("INSERT INTO tf_auth_session(session_id,auth_context,subject_name,role_name,created_at,expires_at,revoked) VALUES(?,?,?,?,?,?,FALSE)",
                    session.id, kind, subject, role, Timestamp.from(now), Timestamp.from(session.expiry));
            String token = secrets.randomToken();
            insertRefresh(token, session.id, now);
            return grant(session, token);
        });
    }
    public Grant replace(String kind, String subject, String role, String previousRefresh) {
        return transactions.execute(status -> {
            Grant grant = create(kind, subject, role);
            revoke(kind, previousRefresh);
            return grant;
        });
    }
    public Grant refresh(String kind, String token) {
        if (token == null || token.length() > 200) return null;
        return transactions.execute(status -> {
            Refresh refresh = findRefresh(SessionSecrets.hash(token));
            if (refresh == null) return null;
            // All family operations serialize on the family row, including concurrent refreshes.
            Session session = findSession(refresh.session, true);
            if (session == null || !session.kind.equals(kind) || !active(session)) return null;
            if (!identityExists(session)) { revokeId(session.id); return null; }
            // MySQL REPEATABLE READ keeps the initial plain SELECT snapshot. Use
            // current locking reads after acquiring the family lock so a waiter
            // observes the rotation that committed while it was blocked.
            refresh = findRefresh(refresh.hash, true);
            Instant now = Instant.now();
            String replacement = secrets.nextRefresh(token);
            if (refresh.used != null) {
                if (Duration.between(refresh.used, now).toMillis() <= settings.graceSeconds * 1000) {
                    Refresh next = refresh.replacement == null ? null : findRefresh(refresh.replacement, true);
                    if (next != null && next.used == null
                            && SessionSecrets.equal(next.hash, SessionSecrets.hash(replacement))) return grant(session, replacement);
                    // A further rotation won the race: do not revoke a legitimate parallel session.
                    throw new RefreshBusyException();
                }
                revokeId(session.id); // Commit revocation before returning 401.
                return null;
            }
            insertRefresh(replacement, session.id, now);
            jdbc.update("UPDATE tf_refresh_token SET used_at=?, replacement_hash=? WHERE token_hash=?",
                    Timestamp.from(now), SessionSecrets.hash(replacement), refresh.hash);
            return grant(session, replacement);
        });
    }
    public boolean valid(Claims claims, String kind) {
        Session session = findSession(claims.get("sid", String.class), false);
        return session != null && session.kind.equals(kind) && active(session)
                && session.subject.equals(claims.getSubject())
                && session.role.equalsIgnoreCase(claims.get("role", String.class)) && identityExists(session);
    }
    public void revoke(String kind, String token) {
        if (token == null || token.length() > 200) return;
        transactions.executeWithoutResult(status -> {
            Refresh refresh = findRefresh(SessionSecrets.hash(token));
            if (refresh == null) return;
            Session session = findSession(refresh.session, true);
            if (session != null && session.kind.equals(kind)) revokeId(session.id);
        });
    }
    private void revokeId(String id) { jdbc.update("UPDATE tf_auth_session SET revoked=TRUE WHERE session_id=?", id); }
    @Scheduled(initialDelay = 3600000, fixedDelay = 3600000)
    public void purgeExpiredFamilies() {
        // Only new authentication tables; keep tombstones until a day after absolute expiry.
        jdbc.update("DELETE FROM tf_auth_session WHERE expires_at<?",
                Timestamp.from(Instant.now().minusSeconds(86400)));
    }
    private boolean active(Session session) { return !session.revoked && session.expiry.isAfter(Instant.now()); }
    private boolean identityExists(Session session) {
        return "member".equals(session.kind) ? members.existsByEmail(session.subject)
                : users.findByUsername(session.subject).map(user -> user.getRole().equalsIgnoreCase(session.role)).orElse(false);
    }
    private Grant grant(Session session, String refresh) {
        long remaining = Math.max(1, Duration.between(Instant.now(), session.expiry).getSeconds());
        long age = Math.min(settings.accessSeconds, remaining);
        return new Grant(jwt.generateSessionToken(session.subject, session.role, session.kind, session.id, age), refresh, age, remaining);
    }
    private void insertRefresh(String token, String session, Instant now) {
        jdbc.update("INSERT INTO tf_refresh_token(token_hash,session_id,created_at) VALUES(?,?,?)",
                SessionSecrets.hash(token), session, Timestamp.from(now));
    }
    private Session findSession(String id, boolean lock) {
        List<Session> rows = jdbc.query("SELECT * FROM tf_auth_session WHERE session_id=?" + (lock ? " FOR UPDATE" : ""),
                (rs, n) -> new Session(rs.getString("session_id"), rs.getString("auth_context"),
                        rs.getString("subject_name"), rs.getString("role_name"),
                        rs.getTimestamp("expires_at").toInstant(), rs.getBoolean("revoked")), id);
        return rows.isEmpty() ? null : rows.get(0);
    }
    private Refresh findRefresh(String hash) {
        return findRefresh(hash, false);
    }
    private Refresh findRefresh(String hash, boolean lock) {
        List<Refresh> rows = jdbc.query("SELECT * FROM tf_refresh_token WHERE token_hash=?" + (lock ? " FOR UPDATE" : ""), (rs, n) -> {
            Timestamp used = rs.getTimestamp("used_at");
            return new Refresh(rs.getString("token_hash"), rs.getString("session_id"),
                    used == null ? null : used.toInstant(), rs.getString("replacement_hash"));
        }, hash);
        return rows.isEmpty() ? null : rows.get(0);
    }
    public static class RefreshBusyException extends RuntimeException {}
}
