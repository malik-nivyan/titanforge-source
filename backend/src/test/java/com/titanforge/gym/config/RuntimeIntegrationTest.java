package com.titanforge.gym.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.net.URI;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Real HTTP server and real JPA repositories. Never connects to an external database. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("verification")
@Import(RuntimeIntegrationTest.FailureEndpoint.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RuntimeIntegrationTest {
    private static final String DATABASE = "jdbc:h2:mem:titanforge_" + UUID.randomUUID()
            + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static final String KEY = UUID.randomUUID().toString() + UUID.randomUUID();
    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void isolatedConfiguration(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DATABASE);
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.H2Dialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.sql.init.mode", () -> "never");
        registry.add("app.bootstrap.enabled", () -> "false");
        registry.add("app.jwt.secret", () -> KEY);
        registry.add("app.jwt.expiration-ms", () -> "3600000");
        registry.add("app.cors.allowed-origins", () -> "http://localhost:5173");
        registry.add("app.security.rate-limit.login", () -> "50");
        registry.add("app.security.rate-limit.signup", () -> "50");
        registry.add("app.security.rate-limit.window-ms", () -> "60000");
        registry.add("app.security.trusted-proxy-addresses", () -> "");
        registry.add("spring.autoconfigure.exclude", () ->
                "org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration");
        registry.add("spring.main.banner-mode", () -> "off");
    }

    @LocalServerPort private int port;
    @Autowired private ObjectMapper json;
    @Autowired private DataSource dataSource;
    @Autowired private UserRepository users;
    @Autowired private PlatformMemberRepository members;
    @Autowired private GymRepository gyms;
    @Autowired private TrainerRepository trainers;
    @Autowired private MembershipRepository memberships;
    @Autowired private MemberRepository staffMembers;
    @Autowired private SubscriptionPlanRepository plans;
    @Autowired private PasswordEncoder encoder;
    private Gym gym;
    private SubscriptionPlan plan;
    private String adminToken;
    private String staffToken;

    @BeforeAll
    void fixtures() throws Exception {
        try (var connection = dataSource.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:titanforge_"),
                    "Runtime verification must use only its disposable in-memory database");
        }
        for (String role : List.of("Admin", "Staff")) {
            users.save(User.builder().username("verification-" + role).role(role)
                    .password(encoder.encode(PASSWORD)).build());
        }
        gym = gyms.save(Gym.builder().name("Verification Gym").city("Lahore").build());
        trainers.save(Trainer.builder().trainerId(101).firstName("Test").lastName("Coach")
                .email("private@example.invalid").phone("0000000000").gymId(gym.getGymId())
                .specialization("Strength").build());
        memberships.save(Membership.builder().membershipId(101).name("Fixture").durationMonths(1).fee(java.math.BigDecimal.ZERO).build());
        staffMembers.save(Member.builder().memberId(101).firstName("Test").lastName("Member")
                .status("Active").joinDate(LocalDate.now()).trainerId(101).membershipId(101).build());
        plan = plans.save(SubscriptionPlan.builder().name("Verification").monthlyFee(java.math.BigDecimal.ZERO).checkinsPerMonth(1).build());
        adminToken = login("/api/auth/login", Map.of("username", "verification-Admin", "password", PASSWORD));
        staffToken = login("/api/auth/login", Map.of("username", "verification-Staff", "password", PASSWORD));
    }

    @Test @Order(1)
    void startupAndPublicDataUseRealPersistenceAndRedactTrainers() throws Exception {
        assertEquals(200, send("GET", "/api/gyms", null, null).statusCode());
        var detail = send("GET", "/api/gyms/" + gym.getGymId(), null, null);
        assertEquals(200, detail.statusCode());
        assertEquals("Verification Gym", json.readTree(detail.body()).path("name").asText());
        var response = send("GET", "/api/gyms/" + gym.getGymId() + "/trainers", null, null);
        assertEquals(200, response.statusCode());
        JsonNode trainer = json.readTree(response.body()).get(0);
        assertEquals(Set.of("trainerId", "firstName", "lastName", "specialization"),
                json.convertValue(trainer, Map.class).keySet());
        assertEquals("Strength", trainer.path("specialization").asText());
        assertEquals(200, send("GET", "/api/plans", null, null).statusCode());
    }

    @Test @Order(2)
    void realPasswordAuthenticationAndStaffLookupPermissions() throws Exception {
        assertEquals(401, send("POST", "/api/auth/login",
                Map.of("username", "verification-Staff", "password", UUID.randomUUID().toString()), null).statusCode());
        for (String path : List.of("/api/dashboard/stats", "/api/members", "/api/trainers", "/api/memberships", "/api/payments")) {
            assertEquals(200, send("GET", path, null, staffToken).statusCode(), path);
            assertEquals(401, send("GET", path, null, null).statusCode(), path);
        }
        assertEquals(403, send("POST", "/api/trainers",
                Map.of("trainerId", 102, "firstName", "Test", "lastName", "Coach"), staffToken).statusCode());
        assertEquals(403, send("GET", "/api/subscriptions/me", null, staffToken).statusCode());
    }

    @Test @Order(3)
    void memberSignupLoginIsolationAndStoredHash() throws Exception {
        String email = UUID.randomUUID() + "@example.invalid";
        String token = register(email);
        var stored = members.findByEmail(email).orElseThrow();
        assertNotEquals(PASSWORD, stored.getPasswordHash());
        assertTrue(encoder.matches(PASSWORD, stored.getPasswordHash()));
        assertEquals(401, send("POST", "/api/member-auth/login",
                Map.of("email", email, "password", UUID.randomUUID().toString()), null).statusCode());
        String loginToken = login("/api/member-auth/login", Map.of("email", email, "password", PASSWORD));
        assertEquals(200, send("GET", "/api/favorites/me", null, loginToken).statusCode());
        assertEquals(403, send("GET", "/api/members", null, token).statusCode());
        assertEquals(403, send("GET", "/api/trainers", null, token).statusCode());
        assertEquals(409, send("POST", "/api/member-auth/signup",
                Map.of("fullName", "Test Member", "email", email, "password", PASSWORD), null).statusCode());
    }

    @Test @Order(4)
    void memberSubscriptionFavoritesAndCheckinPersistThroughHttp() throws Exception {
        String token = register(UUID.randomUUID() + "@example.invalid");
        String otherToken = register(UUID.randomUUID() + "@example.invalid");
        assertEquals(200, send("POST", "/api/subscriptions/subscribe", Map.of("planId", plan.getPlanId()), token).statusCode());
        assertEquals(200, send("GET", "/api/subscriptions/me", null, token).statusCode());
        String favorite = "/api/favorites/" + gym.getGymId();
        assertEquals(200, send("POST", favorite, Map.of(), token).statusCode());
        assertEquals(200, send("POST", favorite, Map.of(), token).statusCode());
        assertEquals(1, json.readTree(send("GET", "/api/favorites/me", null, token).body()).size());
        assertEquals(0, json.readTree(send("GET", "/api/favorites/me", null, otherToken).body()).size());
        assertEquals(200, send("POST", "/api/checkins", Map.of("gymId", gym.getGymId()), token).statusCode());
        assertEquals(400, send("POST", "/api/checkins", Map.of("gymId", gym.getGymId()), token).statusCode());
        assertEquals(1, json.readTree(send("GET", "/api/checkins/me", null, token).body()).size());
        assertEquals(204, send("DELETE", favorite, null, token).statusCode());
        assertEquals(200, send("POST", "/api/subscriptions/cancel", Map.of(), token).statusCode());
        assertEquals(403, send("POST", "/api/checkins", Map.of("gymId", gym.getGymId()), token).statusCode());
    }

    @Test @Order(5)
    void staffCanUpdateFixturesAndManageSyntheticPaymentRecords() throws Exception {
        var member = send("PUT", "/api/members/101", Map.of(
                "firstName", "Updated", "lastName", "Member", "status", "Active",
                "joinDate", LocalDate.now().toString(), "trainerId", 101, "membershipId", 101), staffToken);
        assertEquals(200, member.statusCode());
        assertEquals("Updated", staffMembers.findById(101).orElseThrow().getFirstName());
        var trainer = send("POST", "/api/trainers", Map.of(
                "trainerId", 102, "firstName", "New", "lastName", "Coach", "gymId", gym.getGymId()), adminToken);
        assertEquals(200, trainer.statusCode());
        assertEquals(200, send("PUT", "/api/trainers/102", Map.of(
                "firstName", "Updated", "lastName", "Coach", "gymId", gym.getGymId()), adminToken).statusCode());
        // Synthetic accounting record in disposable H2 only; no payment gateway is called.
        var recorded = send("POST", "/api/payments", Map.of(
                "memberId", 101, "amount", 1, "paymentDate", LocalDate.now().toString(),
                "paymentMethod", "Cash", "status", "Pending"), staffToken);
        assertEquals(200, recorded.statusCode());
        int paymentId = json.readTree(recorded.body()).path("paymentId").asInt();
        assertTrue(paymentId > 0);
        assertEquals(204, send("DELETE", "/api/payments/" + paymentId, null, staffToken).statusCode());
        assertEquals(1, json.readTree(send("GET", "/api/payments/deleted", null, staffToken).body()).size());
        assertEquals(200, send("POST", "/api/payments/" + paymentId + "/restore", Map.of(), staffToken).statusCode());
        assertEquals(1, json.readTree(send("GET", "/api/payments", null, staffToken).body()).size());
        var stats = json.readTree(send("GET", "/api/dashboard/stats", null, staffToken).body());
        assertEquals(1, stats.path("totalMembers").asLong());
    }

    @Test @Order(6)
    void expiredAndInvalidTokensCannotReachProtectedApi() throws Exception {
        String expired = Jwts.builder().subject("verification-Staff").claim("role", "Staff")
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(KEY.getBytes(StandardCharsets.UTF_8))).compact();
        assertEquals(401, send("GET", "/api/members", null, expired).statusCode());
        assertEquals(401, send("GET", "/api/members", null, "invalid-token").statusCode());
    }

    @Test @Order(7)
    void invalidRequestsPreserveStatusAndDoNotDiscloseInternals() throws Exception {
        assertEquals(400, send("GET", "/api/gyms/not-an-id", null, null).statusCode());
        assertEquals(404, send("GET", "/api/not-a-route", null, adminToken).statusCode());
        var failure = send("GET", "/api/verification/failure", null, adminToken);
        assertEquals(500, failure.statusCode());
        assertEquals("An unexpected error occurred. Please try again later.", json.readTree(failure.body()).path("message").asText());
        assertFalse(failure.body().contains("internal-test-detail"));
        assertEquals(400, send("POST", "/api/member-auth/signup",
                Map.of("fullName", "Test Member", "email", "invalid", "password", "short"), null).statusCode());
    }

    @Test @Order(8)
    void corsAllowsOnlyTheConfiguredOrigin() throws Exception {
        for (String origin : List.of("http://localhost:5173", "https://untrusted.example")) {
            var request = HttpRequest.newBuilder(uri("/api/gyms"))
                    .header("Origin", origin).header("Access-Control-Request-Method", "GET")
                    .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build();
            var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if (origin.startsWith("http://localhost")) {
                assertEquals(200, response.statusCode());
                assertEquals(origin, response.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
            } else {
                assertEquals(403, response.statusCode());
                assertTrue(response.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
            }
        }
    }

    @Test @Order(10)
    void unauthenticatedStaffLoginWorksThroughSameOriginProxy() throws Exception {
        var body = Map.of("username", "verification-Staff", "password", PASSWORD);
        assertEquals(403, proxiedAuthPost("/api/auth/login", body, false));
        assertEquals(200, proxiedAuthPost("/api/auth/login", body, true));
    }

    @Test @Order(11)
    void unauthenticatedMemberLoginWorksThroughSameOriginProxy() throws Exception {
        String email = UUID.randomUUID() + "@example.invalid";
        register(email);
        var body = Map.of("email", email, "password", PASSWORD);
        assertEquals(403, proxiedAuthPost("/api/member-auth/login", body, false));
        assertEquals(200, proxiedAuthPost("/api/member-auth/login", body, true));
    }

    @Test @Order(12)
    void unauthenticatedMemberSignupWorksThroughSameOriginProxy() throws Exception {
        String email = UUID.randomUUID() + "@example.invalid";
        var body = Map.of("fullName", "Test Member", "email", email, "password", PASSWORD);
        assertEquals(403, proxiedAuthPost("/api/member-auth/signup", body, false));
        assertFalse(members.existsByEmail(email));
        assertEquals(200, proxiedAuthPost("/api/member-auth/signup", body, true));
        assertTrue(encoder.matches(PASSWORD, members.findByEmail(email).orElseThrow().getPasswordHash()));
    }

    // Model the actual HTTP headers supplied by Vite, including a browser-facing
    // development hostname outside the direct-backend cross-origin allowlist.
    // Socket transport permits an explicit Host without changing JDK-wide HTTP settings.
    private int proxiedAuthPost(String path, Object body, boolean preserveHost) throws Exception {
        byte[] payload = json.writeValueAsBytes(body);
        String host = preserveHost ? "192.0.2.10:5173" : "127.0.0.1:" + port;
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            String headers = "POST " + path + " HTTP/1.1\r\n"
                    + "Host: " + host + "\r\n"
                    + "Origin: http://192.0.2.10:5173\r\n"
                    + "Content-Type: application/json\r\n"
                    + "Content-Length: " + payload.length + "\r\n"
                    + "Connection: close\r\n\r\n";
            var output = socket.getOutputStream();
            output.write(headers.getBytes(StandardCharsets.US_ASCII));
            output.write(payload);
            output.flush();
            var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String status = reader.readLine();
            assertNotNull(status, "Expected an HTTP response");
            int code = Integer.parseInt(status.split(" ")[1]);
            // Drain without logging the response, which may contain a test JWT.
            while (reader.readLine() != null) { }
            return code;
        }
    }

    @Test @Order(99)
    void authenticationThrottlingReturns429OverRealHttp() throws Exception {
        HttpResponse<String> response = null;
        for (int i = 0; i < 51; i++) {
            response = send("POST", "/api/auth/login", Map.of("username", "absent", "password", PASSWORD), null);
            if (response.statusCode() == 429) break;
        }
        assertEquals(429, response.statusCode());
        assertTrue(Long.parseLong(response.headers().firstValue("Retry-After").orElse("0")) > 0);
    }

    private String register(String email) throws Exception {
        return login("/api/member-auth/signup", Map.of("fullName", "Test Member", "email", email, "password", PASSWORD));
    }

    private String login(String path, Object body) throws Exception {
        var response = send("POST", path, body, null);
        assertEquals(200, response.statusCode(), "Authentication request failed");
        String token = json.readTree(response.body()).path("token").asText();
        assertFalse(token.isBlank(), "Expected an authentication token");
        return token;
    }

    private URI uri(String path) { return URI.create("http://127.0.0.1:" + port + path); }

    private HttpResponse<String> send(String method, String path, Object body, String token) throws Exception {
        var request = HttpRequest.newBuilder(uri(path)).header("Content-Type", "application/json");
        if (method.equals("POST") && path.equals("/api/payments")) request.header("Idempotency-Key", UUID.randomUUID().toString());
        if (token != null) request.header("Authorization", "Bearer " + token);
        request.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        return HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @RestController
    static class FailureEndpoint {
        @GetMapping("/api/verification/failure")
        public void fail() { throw new IllegalStateException("internal-test-detail"); }
    }
}
