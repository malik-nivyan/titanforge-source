package com.titanforge.gym.repository;

import com.titanforge.gym.model.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainerRepository extends JpaRepository<Trainer, Integer>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Trainer> {
    List<Trainer> findByGymId(Integer gymId);
}