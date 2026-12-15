package com.titanforge.gym.controller;

import com.titanforge.gym.model.Trainer;
import com.titanforge.gym.repository.TrainerRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerRepository trainerRepository;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;

    public TrainerController(TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    @GetMapping("/page") public com.titanforge.gym.service.ReportQueries.Page<Trainer> page(@RequestParam(defaultValue="")String query,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){var ids=tenancy.scopedTrainerIds();if(ids==null)return com.titanforge.gym.service.AdministrativeSearch.page(trainerRepository,java.util.List.of("trainerId","firstName","lastName","specialization","phone","email"),"trainerId",query,page,size);var rows=trainerRepository.findAllById(ids).stream().filter(t->(t.getFirstName()+" "+t.getLastName()).toLowerCase().contains(query.toLowerCase())).sorted(java.util.Comparator.comparing(com.titanforge.gym.model.Trainer::getTrainerId)).toList();int start=Math.min(rows.size(),page*size),end=Math.min(rows.size(),start+size);return new com.titanforge.gym.service.ReportQueries.Page<>(rows.subList(start,end),rows.size(),page,size,(rows.size()+size-1)/size);}
    @GetMapping
    public List<Trainer> getAll() {
        var ids=tenancy.scopedTrainerIds();return trainerRepository.findAll().stream().filter(t->ids==null||ids.contains(t.getTrainerId())).toList();
    }

    @PostMapping
    public ResponseEntity<Trainer> create(@Valid @RequestBody Trainer trainer) {
        trainer.setGymId(tenancy.creationGym(trainer.getGymId()));return ResponseEntity.ok(trainerRepository.save(trainer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Trainer> update(@PathVariable Integer id, @Valid @RequestBody Trainer trainer) {
        tenancy.requireTrainer(id);if (!trainerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        trainer.setGymId(trainerRepository.findById(id).orElseThrow().getGymId());trainer.setTrainerId(id);
        return ResponseEntity.ok(trainerRepository.save(trainer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!trainerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        trainerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
