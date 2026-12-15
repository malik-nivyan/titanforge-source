package com.titanforge.gym.controller;

import com.titanforge.gym.dto.*;
import com.titanforge.gym.model.PlatformMember;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.security.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "cookie")
public class CookieAuthController {
    private final UserRepository users;
    private final PlatformMemberRepository members;
    private final PasswordEncoder encoder;
    private final CookieSessions sessions;
    private final CookieSettings settings;
    private final ContextCsrfRepository csrf;
    private final TransactionTemplate transactions;
    public CookieAuthController(UserRepository users, PlatformMemberRepository members, PasswordEncoder encoder,
                                CookieSessions sessions, CookieSettings settings, ContextCsrfRepository csrf,
                                PlatformTransactionManager manager) {
        this.users = users; this.members = members; this.encoder = encoder;
        this.sessions = sessions; this.settings = settings; this.csrf = csrf;
        this.transactions = new TransactionTemplate(manager);
    }
    @GetMapping({"/auth/csrf", "/member-auth/csrf"})
    public Map<String, String> csrf(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }
    @PostMapping("/auth/login")
    public ResponseEntity<?> staffLogin(@Valid @RequestBody LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        var user = users.findByUsername(body.getUsername()).orElse(null);
        if (user == null || !encoder.matches(body.getPassword(), user.getPassword())
                || !Set.of("ADMIN", "STAFF").contains(user.getRole().toUpperCase(Locale.ROOT))) return unauthorized();
        issue("staff", sessions.replace("staff", user.getUsername(), user.getRole(),
                settings.read(request, "staff", "refresh")), request, response, true);
        return ResponseEntity.ok(Map.of("username", user.getUsername(), "role", user.getRole()));
    }
    @PostMapping("/member-auth/login")
    public ResponseEntity<?> memberLogin(@Valid @RequestBody MemberLoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        var member = members.findByEmail(body.getEmail()).orElse(null);
        if (member == null || !encoder.matches(body.getPassword(), member.getPasswordHash())) return unauthorized();
        issue("member", sessions.replace("member", member.getEmail(), "MEMBER",
                settings.read(request, "member", "refresh")), request, response, true);
        return ResponseEntity.ok(memberProfile(member));
    }
    @PostMapping("/member-auth/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody MemberSignupRequest body, HttpServletRequest request, HttpServletResponse response) {
        if (members.existsByEmail(body.getEmail())) return ResponseEntity.status(409).body(Map.of("message", "An account with this email already exists."));
        // Commit the account and session before publishing authentication cookies.
        Signup result = transactions.execute(status -> {
            var member = members.saveAndFlush(PlatformMember.builder().fullName(body.getFullName()).email(body.getEmail())
                    .passwordHash(encoder.encode(body.getPassword())).phone(body.getPhone()).joinedDate(LocalDate.now()).build());
            var grant = sessions.replace("member", member.getEmail(), "MEMBER", settings.read(request, "member", "refresh"));
            return new Signup(member, grant);
        });
        issue("member", result.grant(), request, response, true);
        return ResponseEntity.ok(memberProfile(result.member()));
    }
    private record Signup(PlatformMember member, CookieSessions.Grant grant) {}
    @GetMapping("/auth/me")
    public ResponseEntity<?> staffMe(Principal principal) {
        if (principal == null) return unauthorized();
        return users.findByUsername(principal.getName())
                .map(user -> ResponseEntity.ok((Object) Map.of("username", user.getUsername(), "role", user.getRole())))
                .orElseGet(this::unauthorized);
    }
    @GetMapping("/member-auth/me")
    public ResponseEntity<?> memberMe(Principal principal) {
        if (principal == null) return unauthorized();
        return members.findByEmail(principal.getName()).map(member -> ResponseEntity.ok((Object) memberProfile(member)))
                .orElseGet(this::unauthorized);
    }
    @PostMapping({"/auth/refresh", "/member-auth/refresh"})
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        String kind = CookieSettings.context(request.getServletPath());
        CookieSessions.Grant grant;
        try { grant = sessions.refresh(kind, settings.read(request, kind, "refresh")); }
        catch (CookieSessions.RefreshBusyException ex) {
            return ResponseEntity.status(409).header("Retry-After", "1").body(Map.of("message", "A newer refresh completed. Retry using the current cookies."));
        }
        if (grant == null) { settings.clear(response, kind); return unauthorized(); }
        issue(kind, grant, request, response, false);
        return ResponseEntity.noContent().build();
    }
    @PostMapping({"/auth/logout", "/member-auth/logout"})
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        String kind = CookieSettings.context(request.getServletPath());
        sessions.revoke(kind, settings.read(request, kind, "refresh"));
        settings.clear(response, kind);
        response.setHeader("Cache-Control", "no-store");
        return ResponseEntity.noContent().build();
    }
    private void issue(String kind, CookieSessions.Grant grant, HttpServletRequest request, HttpServletResponse response, boolean renewCsrf) {
        settings.write(response, kind, "access", grant.access(), grant.accessAge());
        settings.write(response, kind, "refresh", grant.refresh(), grant.refreshAge());
        if (renewCsrf) csrf.saveToken(null, request, response);
        response.setHeader("Cache-Control", "no-store");
    }
    private Map<String, Object> memberProfile(PlatformMember member) {
        return Map.of("memberId", member.getMemberId(), "fullName", member.getFullName(), "email", member.getEmail());
    }
    private ResponseEntity<Object> unauthorized() {
        return ResponseEntity.status(401).body(Map.of("message", "Authentication required or session expired."));
    }
}
