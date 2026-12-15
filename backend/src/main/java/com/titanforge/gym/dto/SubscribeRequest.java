package com.titanforge.gym.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubscribeRequest {
    @NotNull
    private Integer planId;
}