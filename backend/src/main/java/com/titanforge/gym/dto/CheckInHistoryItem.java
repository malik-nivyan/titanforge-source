package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CheckInHistoryItem {
    private Integer checkinId;
    private String gymName;
    private String gymCity;
    private LocalDateTime checkinTime;
}