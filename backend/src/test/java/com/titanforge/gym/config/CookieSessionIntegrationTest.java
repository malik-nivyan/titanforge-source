package com.titanforge.gym.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.titanforge.gym.model.User;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.security.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import javax.sql.DataSource;
import java.net.*;
import java.net.http.*;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"verification", "cookie-local"})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CookieSessionIntegrationTest {
    private static final String DB = "jdbc:h2:mem:cookie_" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String KEY = UUID.randomUUID().toString() + UUID.randomUUID();
    @DynamicPropertySource static void isolated(DynamicPropertyRegistry r) {
        r.add("app.auth.mode", () -> "cookie");
        r.add("app.auth.cookies.secure", () -> "false");
        r.add("app.auth.access-seconds", () -> "60");
        r.add("app.auth.staff-session-seconds", () -> "3600");
        r.add("app.auth.member-session-seconds", () -> "7200");
        r.add("app.auth.refresh-grace-seconds", () -> "5");
        r.add("spring.datasource.url", () -> DB);
        r.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        r.add("spring.datasource.username", () -> "sa");
        r.add("spring.datasource.password", () -> "");
        r.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.H2Dialect");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "always");
        r.add("spring.sql.init.data-locations", () -> "file:./cookie-session-migration.sql");
        r.add("app.bootstrap.enabled", () -> "false");
        r.add("app.jwt.secret", () -> KEY);
        r.add("app.jwt.expiration-ms", () -> "3600000");
        r.add("app.cors.allowed-origins", () -> "http://localhost:5173");
        r.add("app.security.rate-limit.login", () -> "100");
        r.add("app.security.rate-limit.signup", () -> "100");
        r.add("spring.autoconfigure.exclude", () -> "org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration");
    }
    @LocalServerPort int port;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;
    @Autowired UserRepository users;
    @Autowired PlatformMemberRepository members;
    @Autowired PasswordEncoder encoder;
    @Autowired CookieSessions sessions;
    @Autowired JwtUtil jwt;

    @BeforeAll void fixtures() throws Exception {
        try (var c = dataSource.getConnection()) {
            assertTrue(c.getMetaData().getURL().startsWith("jdbc:h2:mem:cookie_"));
        }
        users.save(User.builder().username("cookie-admin").role("Admin").password(encoder.encode(PASSWORD)).build());
        users.save(User.builder().username("cookie-staff").role("Staff").password(encoder.encode(PASSWORD)).build());
    }

    @Test @Order(1) void loginRequiresCsrfAndReturnsOnlyProfileAndScopedCookies() throws Exception {
        Browser browser = new Browser();
        var missing = browser.send("POST", "/api/auth/login", staffBody(), null);
        assertEquals(403, missing.statusCode());
        var invalid = browser.send("POST", "/api/auth/login", staffBody(), "invalid");
        assertEquals(403, invalid.statusCode());
        assertEquals(200, browser.control("/api/auth/login", staffBody()).statusCode());
        var profile = json.readTree(browser.send("GET", "/api/auth/me", null, null).body());
        assertEquals("cookie-staff", profile.path("username").asText());
        assertFalse(profile.has("token"));
        HttpCookie access = browser.cookie("tf_staff_access");
        HttpCookie refresh = browser.cookie("tf_staff_refresh");
        assertTrue(access.isHttpOnly());
        assertTrue(refresh.isHttpOnly());
        assertEquals("/", access.getPath());
        assertEquals("/api/auth", refresh.getPath());
        assertTrue(access.getMaxAge() <= 60 && access.getMaxAge() > 0);
        assertTrue(refresh.getMaxAge() <= 3600 && refresh.getMaxAge() > 0);
        assertEquals(200, browser.send("GET", "/api/members", null, null).statusCode());
        assertEquals(403, browser.control("/api/trainers", Map.of("trainerId", 9, "firstName", "Test", "lastName", "Coach")).statusCode());
    }

    @Test @Order(1) void signupAndMemberLoginHashPasswordsAndNeverReturnTokens() throws Exception {
        Browser browser = new Browser();
        String email = UUID.randomUUID() + "@example.invalid";
        var response = browser.control("/api/member-auth/signup", memberBody(email));
        assertEquals(200, response.statusCode());
        assertFalse(json.readTree(response.body()).has("token"));
        assertTrue(encoder.matches(PASSWORD, members.findByEmail(email).orElseThrow().getPasswordHash()));
        assertEquals(204, browser.control("/api/member-auth/logout", Map.of()).statusCode());
        assertEquals(200, browser.control("/api/member-auth/login", Map.of("email", email, "password", PASSWORD)).statusCode());
        assertEquals(200, browser.send("GET", "/api/member-auth/me", null, null).statusCode());
        assertEquals(401, browser.send("GET", "/api/members", null, null).statusCode());
    }

    @Test @Order(1) void staffAndMemberSessionsAndLogoutRemainIndependent() throws Exception {
        Browser browser = signedInBoth();
        String memberRefresh = browser.cookie("tf_member_refresh").getValue();
        String staffAccess = browser.cookie("tf_staff_access").getValue();
        assertEquals(204, browser.control("/api/auth/logout", Map.of()).statusCode());
        assertEquals(401, browser.send("GET", "/api/auth/me", null, null).statusCode());
        assertEquals(200, browser.send("GET", "/api/member-auth/me", null, null).statusCode());
        assertTrue(SessionSecrets.equal(memberRefresh, browser.cookie("tf_member_refresh").getValue()));
        assertFalse(jwt.sessionClaims(staffAccess, "member").isPresent());
        assertTrue(jwt.sessionClaims(staffAccess, "staff").isPresent());
        assertFalse(sessions.valid(jwt.sessionClaims(staffAccess, "staff").orElseThrow(), "staff"));
        assertEquals(204, browser.control("/api/member-auth/logout", Map.of()).statusCode());
        assertEquals(401, browser.send("GET", "/api/member-auth/me", null, null).statusCode());
    }

    @Test @Order(1) void refreshRotatesHashesAndConcurrentReuseReturnsSameReplacement() throws Exception {
        Browser browser = new Browser();
        browser.control("/api/auth/login", staffBody());
        String original = browser.cookie("tf_staff_refresh").getValue();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            var a = pool.submit(() -> sessions.refresh("staff", original));
            var b = pool.submit(() -> sessions.refresh("staff", original));
            var first = a.get(5, TimeUnit.SECONDS);
            var second = b.get(5, TimeUnit.SECONDS);
            assertNotNull(first);
            assertNotNull(second);
            assertTrue(SessionSecrets.equal(first.refresh(), second.refresh()));
            assertFalse(SessionSecrets.equal(original, first.refresh()));
            assertTrue(sessions.valid(jwt.sessionClaims(first.access(), "staff").orElseThrow(), "staff"));
            Integer stored = jdbc.queryForObject("SELECT COUNT(*) FROM tf_refresh_token WHERE token_hash=?", Integer.class, original);
            assertEquals(0, stored); // Raw refresh token is never stored.
        } finally { pool.shutdownNow(); }
    }

    @Test @Order(1) void replayOutsideGraceRevokesTheWholeFamily() throws Exception {
        Browser browser = new Browser();
        browser.control("/api/auth/login", staffBody());
        String original = browser.cookie("tf_staff_refresh").getValue();
        var next = sessions.refresh("staff", original);
        assertNotNull(next);
        jdbc.update("UPDATE tf_refresh_token SET used_at=? WHERE token_hash=?",
                Timestamp.from(Instant.now().minusSeconds(20)), SessionSecrets.hash(original));
        assertNull(sessions.refresh("staff", original));
        assertNull(sessions.refresh("staff", next.refresh()));
        assertFalse(sessions.valid(jwt.sessionClaims(next.access(), "staff").orElseThrow(), "staff"));
    }

    @Test @Order(1) void refreshEndpointAndExpiredSessionAreEnforced() throws Exception {
        Browser browser = new Browser();
        browser.control("/api/auth/login", staffBody());
        String old = browser.cookie("tf_staff_refresh").getValue();
        assertEquals(403, browser.send("POST", "/api/auth/refresh", Map.of(), null).statusCode());
        String refreshedCsrf = browser.csrf("/api/auth/refresh");
        long count = browser.jar.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("tf_staff_csrf")).count();
        assertEquals(1, count, "Expected one CSRF cookie after initialization");
        byte[] masked = Base64.getUrlDecoder().decode(refreshedCsrf);
        byte[] unmasked = new byte[masked.length / 2];
        for (int i = 0; i < unmasked.length; i++) unmasked[i] = (byte) (masked[i] ^ masked[unmasked.length + i]);
        assertTrue(SessionSecrets.equal(browser.cookie("tf_staff_csrf").getValue(),
                new String(unmasked, java.nio.charset.StandardCharsets.UTF_8)), "CSRF response must match its cookie");
        var refreshed = browser.send("POST", "/api/auth/refresh", Map.of(), refreshedCsrf);
        assertEquals(204, refreshed.statusCode(), "Refresh rejection code: "
                + (refreshed.statusCode() == 403 ? json.readTree(refreshed.body()).path("code").asText() : "none"));
        assertFalse(SessionSecrets.equal(old, browser.cookie("tf_staff_refresh").getValue()));
        String id = jwt.sessionClaims(browser.cookie("tf_staff_access").getValue(), "staff").orElseThrow().get("sid", String.class);
        jdbc.update("UPDATE tf_auth_session SET expires_at=? WHERE session_id=?", Timestamp.from(Instant.now().minusSeconds(10)), id);
        assertEquals(401, browser.send("GET", "/api/auth/me", null, null).statusCode());
        assertEquals(401, browser.control("/api/auth/refresh", Map.of()).statusCode());
    }

    @Test @Order(1) void legacyBearerCannotAuthenticateCookieMode() throws Exception {
        Browser browser = new Browser();
        String legacy = jwt.generateToken("cookie-staff", "Staff");
        var request = HttpRequest.newBuilder(uri("/api/members")).header("Authorization", "Bearer " + legacy).GET().build();
        assertEquals(401, browser.client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
        assertEquals(200, browser.send("GET", "/api/auth/config", null, null).statusCode());
        assertTrue(json.readTree(browser.send("GET", "/api/auth/config", null, null).body()).path("mode").asText().equals("cookie"));
    }

    @Test @Order(1) void crossOriginAndTamperedCsrfAreRejected() throws Exception {
        Browser browser = new Browser();
        String csrf = browser.csrf("/api/auth/login");
        var request = HttpRequest.newBuilder(uri("/api/auth/login")).header("Origin", "https://untrusted.example")
                .header("Content-Type", "application/json").header("X-CSRF-TOKEN", csrf)
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(staffBody()))).build();
        assertEquals(403, browser.client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
        assertEquals(403, browser.send("POST", "/api/auth/login", staffBody(), "invalid").statusCode());
    }

    @Test @Order(2) void expiredAccessCanRefreshWithoutEndingTheFamily() throws Exception {
        Browser browser = new Browser();
        assertEquals(200, browser.control("/api/auth/login", staffBody()).statusCode());
        String id = jwt.sessionClaims(browser.cookie("tf_staff_access").getValue(), "staff").orElseThrow().get("sid", String.class);
        browser.cookie("tf_staff_access").setValue(jwt.generateSessionToken("cookie-staff", "Staff", "staff", id, -60));
        assertEquals(401, browser.send("GET", "/api/auth/me", null, null).statusCode());
        assertEquals(204, browser.control("/api/auth/refresh", Map.of()).statusCode());
        assertEquals(200, browser.send("GET", "/api/auth/me", null, null).statusCode());
    }

    @Test @Order(2) void allUnsafeMethodsRequireCsrfAndSignedOutCsrfCannotBeReused() throws Exception {
        Browser browser = new Browser();
        assertEquals(200, browser.control("/api/auth/login", staffBody()).statusCode());
        for (String method : List.of("POST", "PUT", "PATCH", "DELETE")) {
            assertEquals(403, browser.send(method, "/api/members/999", Map.of(), null).statusCode(), method);
        }
        String csrf = browser.csrf("/api/auth/logout");
        assertEquals(204, browser.send("POST", "/api/auth/logout", Map.of(), csrf).statusCode());
        assertEquals(403, browser.send("POST", "/api/auth/login", staffBody(), csrf).statusCode());
    }

    @Test @Order(2) void olderConcurrentGenerationDoesNotRevokeNewerRotation() throws Exception {
        Browser browser = new Browser();
        browser.control("/api/auth/login", staffBody());
        String original = browser.cookie("tf_staff_refresh").getValue();
        var next = sessions.refresh("staff", original);
        var latest = sessions.refresh("staff", next.refresh());
        assertThrows(CookieSessions.RefreshBusyException.class, () -> sessions.refresh("staff", original));
        assertTrue(sessions.valid(jwt.sessionClaims(latest.access(), "staff").orElseThrow(), "staff"));
    }

    @Test @Order(99) void cookieLoginRateLimitingIsStillEnforced() throws Exception {
        Browser browser = new Browser();
        String csrf = browser.csrf("/api/auth/login");
        HttpResponse<String> response = null;
        for (int i = 0; i < 101; i++) {
            response = browser.send("POST", "/api/auth/login", Map.of("username", "absent", "password", PASSWORD), csrf);
            if (response.statusCode() == 429) break;
        }
        assertEquals(429, response.statusCode());
        assertTrue(Long.parseLong(response.headers().firstValue("Retry-After").orElse("0")) > 0);
    }

    private Browser signedInBoth() throws Exception {
        Browser browser = new Browser();
        assertEquals(200, browser.control("/api/auth/login", staffBody()).statusCode());
        assertEquals(200, browser.control("/api/member-auth/signup", memberBody(UUID.randomUUID() + "@example.invalid")).statusCode());
        return browser;
    }
    private Map<String, String> staffBody() { return Map.of("username", "cookie-staff", "password", PASSWORD); }
    private Map<String, String> memberBody(String email) { return Map.of("fullName", "Test Member", "email", email, "password", PASSWORD); }
    private URI uri(String path) { return URI.create("http://127.0.0.1:" + port + path); }
    private class Browser {
        final CookieManager jar = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        final HttpClient client = HttpClient.newBuilder().cookieHandler(jar).build();
        String csrf(String path) throws Exception {
            String base = path.startsWith("/api/member-auth/") || path.startsWith("/api/checkins")
                    || path.startsWith("/api/favorites") || path.startsWith("/api/subscriptions") ? "/api/member-auth" : "/api/auth";
            var response = send("GET", base + "/csrf", null, null);
            assertEquals(200, response.statusCode(), "CSRF initialization failed");
            return json.readTree(response.body()).path("token").asText();
        }
        HttpResponse<String> control(String path, Object body) throws Exception { return send("POST", path, body, csrf(path)); }
        HttpCookie cookie(String name) {
            return jar.getCookieStore().getCookies().stream().filter(c -> c.getName().equals(name)).findFirst().orElseThrow();
        }
        HttpResponse<String> send(String method, String path, Object body, String csrf) throws Exception {
            var builder = HttpRequest.newBuilder(uri(path)).header("Origin", "http://localhost:5173")
                    .header("Content-Type", "application/json");
            if (csrf != null) builder.header("X-CSRF-TOKEN", csrf);
            builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
