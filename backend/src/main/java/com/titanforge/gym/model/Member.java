package com.titanforge.gym.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "member")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member {

    @Id
    @Column(name = "Member_id")
    private Integer memberId;

    @NotBlank
    @Column(name = "First_name", nullable = false)
    private String firstName;

    @NotBlank
    @Column(name = "Last_name", nullable = false)
    private String lastName;

    @Column(name = "Gender")
    private String gender;

    @Column(name = "Age")
    private Integer age;

    @Column(name = "Phone")
    private String phone;

    @Email
    @Column(name = "Email")
    private String email;

    @Column(name = "Join_date")
    private LocalDate joinDate;

    @Column(name = "Trainer_id")
    private Integer trainerId;

    @Column(name = "Status")
    private String status;

    @Column(name = "Membership_id")
    private Integer membershipId;
    /** Null legacy rows remain hidden from gym staff until reviewed ownership assignment. */
    @Column(name = "Gym_id")
    private Integer gymId;
    @Transient @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private String effectiveStatus;
    @Transient @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private LocalDate expiresOn;
}
