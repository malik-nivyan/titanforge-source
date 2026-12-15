package com.titanforge.gym.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

// A public-facing platform user (someone who signs up on the website to
// browse gyms and subscribe) - separate from the admin "login" table,
// which is for gym staff managing the admin panel.
@Entity
@Table(name = "platform_member")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Member_id")
    private Integer memberId;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Name can only contain letters and spaces")
    @Column(name = "Full_name", nullable = false)
    private String fullName;

    @NotBlank
    @Email(message = "Enter a valid email address")
    @Column(name = "Email", nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(name = "Password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "Phone")
    private String phone;

    @Column(name = "Joined_date")
    private LocalDate joinedDate;
}