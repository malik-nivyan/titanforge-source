package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MemberAuthResponse {
    private String token;
    private Integer memberId;
    private String fullName;
    private String email;
}