package com.titanforge.gym.security;

import jakarta.servlet.http.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.web.csrf.*;
import org.springframework.stereotype.Component;

/** Signed, host-only double-submit cookies, separate for staff and members. */
@Component
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "cookie")
public class ContextCsrfRepository implements CsrfTokenRepository {
    private final CookieSettings settings;
    private final SessionSecrets secrets;
    public ContextCsrfRepository(CookieSettings settings, SessionSecrets secrets) {
        this.settings = settings; this.secrets = secrets;
    }
    @Override public CsrfToken generateToken(HttpServletRequest request) {
        String kind = CookieSettings.context(request.getServletPath());
        String random = secrets.randomToken();
        return new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf",
                random + "." + secrets.sign("csrf|" + kind + "|" + random));
    }
    @Override public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
        String kind = CookieSettings.context(request.getServletPath());
        settings.write(response, kind, "csrf", token == null ? "" : token.getToken(),
                token == null ? 0 : settings.lifetime(kind));
    }
    @Override public CsrfToken loadToken(HttpServletRequest request) {
        String kind = CookieSettings.context(request.getServletPath());
        String value = settings.read(request, kind, "csrf");
        if (value == null || value.length() > 200) return null;
        String[] parts = value.split("\\.", -1);
        if (parts.length != 2 || !SessionSecrets.equal(parts[1], secrets.sign("csrf|" + kind + "|" + parts[0]))) return null;
        return new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", value);
    }
}
