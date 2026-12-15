package com.titanforge.gym.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "gym")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Gym {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Gym_id")
    private Integer gymId;

    @NotBlank
    @Column(name = "Name", nullable = false)
    private String name;

    @NotBlank
    @Column(name = "City", nullable = false)
    private String city;

    @Column(name = "Address")
    private String address;

    @Column(name = "Latitude")
    private Double latitude;

    @Column(name = "Longitude")
    private Double longitude;

    @Column(name = "Phone")
    private String phone;

    @Column(name = "Description", length = 1000)
    private String description;

    @Column(name = "Timings")
    private String timings;

    @Column(name = "Cover_image_url")
    private String coverImageUrl;
}