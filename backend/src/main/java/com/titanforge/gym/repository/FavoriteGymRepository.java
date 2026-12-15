package com.titanforge.gym.repository;

import com.titanforge.gym.model.FavoriteGym;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteGymRepository extends JpaRepository<FavoriteGym, Integer> {
    List<FavoriteGym> findByMemberIdOrderBySavedAtDesc(Integer memberId);
    Optional<FavoriteGym> findByMemberIdAndGymId(Integer memberId, Integer gymId);
    boolean existsByMemberIdAndGymId(Integer memberId, Integer gymId);
}