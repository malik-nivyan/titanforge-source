package com.titanforge.gym.controller;

import com.titanforge.gym.dto.LoginRequest;
import com.titanforge.gym.model.User;
import com.titanforge.gym.repository.UserRepository;
import com.titanforge.gym.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {
    @Test
    void staffLoginReturnsTokenAfterPasswordVerification() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtUtil jwt = configuredJwt();
        AuthController controller = new AuthController(repository, encoder, jwt);
        User staff = User.builder().username("staff-test").password("encoded").role("Staff").build();
        LoginRequest request = new LoginRequest();
        request.setUsername("staff-test");
        request.setPassword("test-password");
        when(repository.findByUsername("staff-test")).thenReturn(Optional.of(staff));
        when(encoder.matches("test-password", "encoded")).thenReturn(true);

        var response = controller.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(jwt.isValid(((com.titanforge.gym.dto.LoginResponse) response.getBody()).getToken()));
    }

    private static JwtUtil configuredJwt() {
        JwtUtil jwt = new JwtUtil();
        ReflectionTestUtils.setField(jwt, "secret", "0123456789abcdef0123456789abcdef");
        ReflectionTestUtils.setField(jwt, "expirationMs", 60_000L);
        ReflectionTestUtils.invokeMethod(jwt, "validateConfiguration");
        return jwt;
    }
}
