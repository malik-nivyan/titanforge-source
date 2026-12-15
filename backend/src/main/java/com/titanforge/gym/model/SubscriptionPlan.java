package com.titanforge.gym.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "subscription_plan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Plan_id")
    private Integer planId;

    @NotBlank
    @Column(name = "Name", nullable = false)
    private String name; // "Basic", "Premium", "Pro"

    @NotNull @DecimalMin("0") @Digits(integer=17, fraction=2)
    @Column(precision = 19, scale = 2, name = "Monthly_fee", nullable = false)
    private BigDecimal monthlyFee;

    // How many gym check-ins this plan allows per month. Null = unlimited.
    @Column(name = "Checkins_per_month")
    @Min(0)
    private Integer checkinsPerMonth;

    @Column(name = "Description", length = 500)
    private String description;
}