package com.titanforge.gym.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

// One row per member's subscription. A member can only have one ACTIVE
// subscription at a time (enforced in the service/controller layer),
// but keeping history means past subscriptions aren't deleted, just
// their status changes.
@Entity
@Table(name = "member_subscription")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Subscription_id")
    private Integer subscriptionId;

    @Column(name = "Member_id", nullable = false)
    private Integer memberId;

    @Column(name = "Plan_id", nullable = false)
    private Integer planId;

    @Column(name = "Start_date", nullable = false)
    private LocalDate startDate;

    // Exclusive entitlement end. Null on grandfathered historical active subscriptions.
    @Column(name = "End_date")
    private LocalDate endDate;

    @Column(name = "Status", nullable = false)
    private String status; // "Active", "Cancelled", "Expired"
}