package com.titanforge.gym.controller;

import com.titanforge.gym.dto.MemberAuthResponse;
import com.titanforge.gym.dto.MemberLoginRequest;
import com.titanforge.gym.dto.MemberSignupRequest;
import com.titanforge.gym.model.PlatformMember;
import com.titanforge.gym.repository.PlatformMemberRepository;
import com.titanforge.gym.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

// Public signup/login for platform members (people browsing/subscribing on
// the website) - completely separate from /api/auth, which is for gym
// staff logging into the admin panel. Different table, different role
// ("MEMBER" vs "ADMIN"/"STAFF"), same JWT machinery underneath.
@RestController
@ConditionalOnProperty(name = "app.auth.mode", havingValue = "legacy", matchIfMissing = true)
@RequestMapping("/api/member-auth")
public class MemberAuthController {

    private final PlatformMemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public MemberAuthController(PlatformMemberRepository memberRepository,
                                PasswordEncoder passwordEncoder,
                                JwtUtil jwtUtil) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody MemberSignupRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(409).body("An account with this email already exists.");
        }

        PlatformMember member = PlatformMember.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .joinedDate(LocalDate.now())
                .build();

        PlatformMember saved = memberRepository.save(member);

        String token = jwtUtil.generateToken(saved.getEmail(), "MEMBER");
        return ResponseEntity.ok(new MemberAuthResponse(token, saved.getMemberId(), saved.getFullName(), saved.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody MemberLoginRequest request) {
        PlatformMember member = memberRepository.findByEmail(request.getEmail()).orElse(null);

        if (member == null || !passwordEncoder.matches(request.getPassword(), member.getPasswordHash())) {
            return ResponseEntity.status(401).body("Invalid email or password.");
        }

        String token = jwtUtil.generateToken(member.getEmail(), "MEMBER");
        return ResponseEntity.ok(new MemberAuthResponse(token, member.getMemberId(), member.getFullName(), member.getEmail()));
    }
}
