package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class FavoriteGymItem {
    private Integer gymId;
    private String gymName;
    private String gymCity;
    private LocalDateTime savedAt;
}