package com.titanforge.gym.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberLoginRequest {

    @NotBlank
    @jakarta.validation.constraints.Size(max=254)
    private String email;

    @NotBlank
    @com.titanforge.gym.security.Utf8Password
    private String password;
}
