package com.titanforge.gym.controller;

import com.titanforge.gym.dto.PublicTrainer;
import com.titanforge.gym.model.Gym;
import com.titanforge.gym.repository.GymRepository;
import com.titanforge.gym.repository.TrainerRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gyms")
public class GymController {

    private final GymRepository gymRepository;
    private final TrainerRepository trainerRepository;

    public GymController(GymRepository gymRepository, TrainerRepository trainerRepository) {
        this.gymRepository = gymRepository;
        this.trainerRepository = trainerRepository;
    }

    @GetMapping
    public List<Gym> getAll() {
        return gymRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Gym> getOne(@PathVariable Integer id) {
        return gymRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/trainers")
    public List<PublicTrainer> trainersForGym(@PathVariable Integer id) {
        return trainerRepository.findByGymId(id).stream()
                .map(trainer -> new PublicTrainer(trainer.getTrainerId(), trainer.getFirstName(),
                        trainer.getLastName(), trainer.getSpecialization()))
                .toList();
    }

    @GetMapping("/search")
    public List<Gym> search(@RequestParam(required = false) String city,
                            @RequestParam(required = false) String q) {
        if (city != null && !city.isBlank()) {
            return gymRepository.findByCityIgnoreCase(city.trim());
        }
        if (q != null && !q.isBlank()) {
            return gymRepository.findByNameContainingIgnoreCase(q.trim());
        }
        return gymRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Gym> create(@Valid @RequestBody Gym gym) {
        gym.setGymId(null);
        return ResponseEntity.ok(gymRepository.save(gym));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Gym> update(@PathVariable Integer id, @Valid @RequestBody Gym gym) {
        if (!gymRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        gym.setGymId(id);
        return ResponseEntity.ok(gymRepository.save(gym));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!gymRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        gymRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
