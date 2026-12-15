package com.titanforge.gym.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "membership")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Membership {

    @Id
    @Column(name = "Membership_id")
    private Integer membershipId;

    @NotBlank
    @Column(name = "Name", nullable = false)
    private String name;

    @Column(name = "Duration_months")
    @NotNull @Min(1)
    private Integer durationMonths;

    @Column(precision = 19, scale = 2, name = "Fee")
    @NotNull @DecimalMin("0") @Digits(integer=17, fraction=2)
    private BigDecimal fee;
    /** Pre-existing packages remain unassigned until an administrator reviews their gym. */
    @Column(name = "Gym_id")
    private Integer gymId;
}
