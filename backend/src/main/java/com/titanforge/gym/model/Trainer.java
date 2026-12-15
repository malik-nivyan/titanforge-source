package com.titanforge.gym.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "trainer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trainer {

    @Id
    @Column(name = "Trainer_id")
    private Integer trainerId;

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

    @Column(name = "Specialization")
    private String specialization;

    @Column(name = "Hire_date")
    private LocalDate hireDate;

    @Column(name = "Gym_id")
    private Integer gymId;
}