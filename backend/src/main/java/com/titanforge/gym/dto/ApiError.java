package com.titanforge.gym.dto;

import lombok.Getter;

import java.time.Instant;

@Getter
public class ApiError {
    private final Instant timestamp;
    private final int status;
    private final String message;

    public ApiError(int status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = Instant.now();
    }
}
