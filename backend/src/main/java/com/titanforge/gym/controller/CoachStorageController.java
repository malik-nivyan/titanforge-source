package com.titanforge.gym.controller;

import com.titanforge.gym.intelligence.*;
import com.titanforge.gym.intelligence.CoachModels.*;
import com.titanforge.gym.exception.BusinessRuleException;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/intelligence")
public class CoachStorageController {
    private final ObjectProvider<CoachStore> optional;
    public CoachStorageController(ObjectProvider<CoachStore> store){optional=store;}
    private CoachStore store(){var s=optional.getIfAvailable();if(s==null)throw new BusinessRuleException(503,"Saved fitness features await database activation. Temporary coaching is available.");return s;}
    private <T>ResponseEntity<T> ok(T value){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(value);}
    private <T>ResponseEntity<T> empty(){return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();}
    @GetMapping("/profile")public ResponseEntity<Profile> profile(Principal p){var value=store().profile(p.getName());return value==null?empty():ok(value);}
    @PutMapping("/profile")public ResponseEntity<Profile> save(@Valid @RequestBody ProfileSave body,Principal p){return ok(store().saveProfile(p.getName(),body));}
    @DeleteMapping("/profile")public ResponseEntity<Void> deleteProfile(Principal p){store().deleteProfile(p.getName());return empty();}
    @GetMapping("/plans")public ResponseEntity<List<CoachStore.Summary>> plans(Principal p){return ok(store().list(p.getName()));}
    @PostMapping("/plans")public ResponseEntity<CoachStore.Saved> savePlan(@Valid @RequestBody PlanSave body,@RequestHeader("Idempotency-Key")String key,Principal p){return ok(store().save(p.getName(),body,key));}
    @GetMapping("/plans/{id}")public ResponseEntity<CoachStore.Saved> plan(@PathVariable long id,Principal p){return ok(store().get(p.getName(),id));}
    @PatchMapping("/plans/{id}")public ResponseEntity<CoachStore.Saved> rename(@PathVariable long id,@Valid @RequestBody Rename body,Principal p){return ok(store().rename(p.getName(),id,body));}
    @DeleteMapping("/plans/{id}")public ResponseEntity<Void> deletePlan(@PathVariable long id,Principal p){store().delete(p.getName(),id);return empty();}
    @PutMapping("/plans/{id}/checklist")public ResponseEntity<CoachStore.Saved> checklist(@PathVariable long id,@Valid @RequestBody Checklist body,Principal p){return ok(store().checklist(p.getName(),id,body));}
}
