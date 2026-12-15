package com.titanforge.gym.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class AuthModeController {
    private final String mode;
    public AuthModeController(@Value("${app.auth.mode:legacy}") String mode) {
        if (!"legacy".equals(mode) && !"cookie".equals(mode)) {
            throw new IllegalStateException("Authentication mode must be legacy or cookie.");
        }
        this.mode = mode;
    }
    @GetMapping("/api/auth/config")
    public Map<String, String> configuration() { return Map.of("mode", mode); }
}
