package com.titanforge.gym.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "check_in")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Checkin_id")
    private Integer checkinId;

    @Column(name = "Member_id", nullable = false)
    private Integer memberId;

    @Column(name = "Gym_id", nullable = false)
    private Integer gymId;

    @Column(name = "Checkin_time", nullable = false)
    private LocalDateTime checkinTime;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(name="Request_key",unique=true,length=36)
    private String requestKey;
}