package com.titanforge.gym.controller;

import com.titanforge.gym.dto.MemberLoginRequest;
import com.titanforge.gym.dto.MemberSignupRequest;
import com.titanforge.gym.model.PlatformMember;
import com.titanforge.gym.repository.PlatformMemberRepository;
import com.titanforge.gym.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemberAuthControllerTest {
    @Test
    void memberLoginReturnsTokenAfterPasswordVerification() {
        PlatformMemberRepository repository = mock(PlatformMemberRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtUtil jwt = configuredJwt();
        MemberAuthController controller = new MemberAuthController(repository, encoder, jwt);
        PlatformMember member = PlatformMember.builder().memberId(8).email("member@example.invalid")
                .fullName("Test Member").passwordHash("encoded").build();
        MemberLoginRequest request = new MemberLoginRequest();
        request.setEmail(member.getEmail());
        request.setPassword("test-password");
        when(repository.findByEmail(member.getEmail())).thenReturn(Optional.of(member));
        when(encoder.matches("test-password", "encoded")).thenReturn(true);

        var response = controller.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(jwt.isValid(((com.titanforge.gym.dto.MemberAuthResponse) response.getBody()).getToken()));
    }

    @Test
    void registrationHashesPasswordBeforePersistence() {
        PlatformMemberRepository repository = mock(PlatformMemberRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtUtil jwt = configuredJwt();
        MemberAuthController controller = new MemberAuthController(repository, encoder, jwt);
        MemberSignupRequest request = new MemberSignupRequest();
        request.setFullName("Test Member");
        request.setEmail("member@example.invalid");
        request.setPassword("test-password");
        when(repository.existsByEmail(request.getEmail())).thenReturn(false);
        when(encoder.encode("test-password")).thenReturn("bcrypt-hash");
        when(repository.save(any(PlatformMember.class))).thenAnswer(invocation -> {
            PlatformMember saved = invocation.getArgument(0);
            assertEquals("bcrypt-hash", saved.getPasswordHash());
            assertEquals(request.getEmail(), saved.getEmail());
            saved.setMemberId(9);
            return saved;
        });

        var response = controller.signup(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(jwt.isValid(((com.titanforge.gym.dto.MemberAuthResponse) response.getBody()).getToken()));
    }

    private static JwtUtil configuredJwt() {
        JwtUtil jwt = new JwtUtil();
        ReflectionTestUtils.setField(jwt, "secret", "0123456789abcdef0123456789abcdef");
        ReflectionTestUtils.setField(jwt, "expirationMs", 60_000L);
        ReflectionTestUtils.invokeMethod(jwt, "validateConfiguration");
        return jwt;
    }
}
