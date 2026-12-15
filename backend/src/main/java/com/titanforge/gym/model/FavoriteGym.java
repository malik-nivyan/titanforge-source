package com.titanforge.gym.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "favorite_gym")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteGym {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Favorite_id")
    private Integer favoriteId;

    @Column(name = "Member_id", nullable = false)
    private Integer memberId;

    @Column(name = "Gym_id", nullable = false)
    private Integer gymId;

    @Column(name = "Saved_at", nullable = false)
    private LocalDateTime savedAt;
}