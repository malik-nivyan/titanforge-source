package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class SubscriptionStatus {
    private Integer subscriptionId;
    private Integer planId;
    private String planName;
    private java.math.BigDecimal monthlyFee;
    private Integer checkinsPerMonth;
    private LocalDate startDate;
    private String status;
    private LocalDate endDate;
    private Integer paymentId;
    private String paymentStatus;
    private SubscriptionStatus pendingRequest;
}