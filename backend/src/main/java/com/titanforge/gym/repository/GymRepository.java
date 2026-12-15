package com.titanforge.gym.repository;

import com.titanforge.gym.model.Gym;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GymRepository extends JpaRepository<Gym, Integer> {
    List<Gym> findByCityIgnoreCase(String city);
    List<Gym> findByNameContainingIgnoreCase(String name);
}