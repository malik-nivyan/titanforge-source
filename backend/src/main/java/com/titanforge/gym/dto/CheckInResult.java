package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CheckInResult {
    private String gymName;
    private LocalDateTime checkinTime;
    private Integer checkinsUsedThisMonth;
    private Integer checkinsPerMonth; // null = unlimited
}