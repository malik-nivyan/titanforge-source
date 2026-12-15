package com.titanforge.gym.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberSignupRequest {

    @NotBlank
    @Size(max=255)
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Name can only contain letters and spaces")
    private String fullName;

    @NotBlank
    @Size(max=254)
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank
    @com.titanforge.gym.security.Utf8Password
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @Size(max=30)
    private String phone;
}
