package com.titanforge.gym.security;

import com.titanforge.gym.repository.PlatformMemberRepository;
import com.titanforge.gym.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CookieSessionLockingTest {
    @Test void duplicateRotationReadsCurrentTokensOnlyAfterTheFamilyLock() throws Exception {
        var dataSource = new DriverManagerDataSource("jdbc:h2:mem:locking_" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        // This connection keeps this test's unique, disposable database alive.
        try (var keepAlive = dataSource.getConnection()) {
            assertTrue(keepAlive.getMetaData().getURL().startsWith("jdbc:h2:mem:locking_"));
            new ResourceDatabasePopulator(new FileSystemResource("./cookie-session-migration.sql")).execute(dataSource);
            var statements = new ArrayList<String>();
            var jdbc = new JdbcTemplate(dataSource) {
                @Override public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
                    statements.add(sql);
                    return super.query(sql, mapper, params);
                }
            };
            var environment = new MockEnvironment();
            environment.setActiveProfiles("cookie-local");
            var settings = new CookieSettings(false, 60, 3600, 7200, 5, environment);
            String key = UUID.randomUUID().toString() + UUID.randomUUID();
            var jwt = new JwtUtil();
            ReflectionTestUtils.setField(jwt, "secret", key);
            ReflectionTestUtils.setField(jwt, "expirationMs", 60000L);
            jwt.validateConfiguration();
            // Interface proxies avoid Java-version-specific bytecode instrumentation.
            var members = mock(PlatformMemberRepository.class, withSettings().mockMaker(org.mockito.MockMakers.PROXY));
            when(members.existsByEmail("member@example.invalid")).thenReturn(true);
            var users = mock(UserRepository.class, withSettings().mockMaker(org.mockito.MockMakers.PROXY));
            var sessions = new CookieSessions(jdbc, new DataSourceTransactionManager(dataSource), settings,
                    new SessionSecrets(key), jwt, users, members);
            var original = sessions.create("member", "member@example.invalid", "MEMBER");
            var first = sessions.refresh("member", original.refresh());
            assertNotNull(first);
            statements.clear();
            var duplicate = sessions.refresh("member", original.refresh());
            assertNotNull(duplicate);
            assertTrue(SessionSecrets.equal(first.refresh(), duplicate.refresh()));
            assertEquals(List.of(
                    "SELECT * FROM tf_refresh_token WHERE token_hash=?",
                    "SELECT * FROM tf_auth_session WHERE session_id=? FOR UPDATE",
                    "SELECT * FROM tf_refresh_token WHERE token_hash=? FOR UPDATE",
                    "SELECT * FROM tf_refresh_token WHERE token_hash=? FOR UPDATE"), statements);
            assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM tf_refresh_token", Integer.class));
            assertTrue(sessions.valid(jwt.sessionClaims(duplicate.access(), "member").orElseThrow(), "member"));
        }
    }
}
