package com.titanforge.gym.security;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Validate the pending additive schema without issuing any DDL. Legacy mode never runs this. */
@Component
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "cookie")
public class CookieSchemaCheck implements SmartInitializingSingleton {
    private final JdbcTemplate jdbc;
    public CookieSchemaCheck(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public void afterSingletonsInstantiated() {
        try {
            jdbc.queryForList("SELECT session_id,auth_context,subject_name,role_name,expires_at,revoked FROM tf_auth_session WHERE 1=0");
            jdbc.queryForList("SELECT token_hash,session_id,created_at,used_at,replacement_hash FROM tf_refresh_token WHERE 1=0");
        } catch (org.springframework.dao.DataAccessException ex) {
            throw new IllegalStateException("Cookie session schema is unavailable. Apply the reviewed additive migration before enabling cookie mode.");
        }
    }
}
