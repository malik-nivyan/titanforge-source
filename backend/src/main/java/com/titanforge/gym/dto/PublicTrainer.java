package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Fields intentionally safe for public gym detail pages. */
@Getter
@AllArgsConstructor
public class PublicTrainer {
    private Integer trainerId;
    private String firstName;
    private String lastName;
    private String specialization;
}
