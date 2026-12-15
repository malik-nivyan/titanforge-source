package com.titanforge.gym.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @NotBlank
    @jakarta.validation.constraints.Size(max=255)
    private String username;

    @NotBlank
    @com.titanforge.gym.security.Utf8Password
    private String password;
}
