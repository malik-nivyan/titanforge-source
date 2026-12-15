package com.titanforge.gym.controller;

import com.titanforge.gym.intelligence.*;import com.titanforge.gym.intelligence.CoachModels.*;import jakarta.validation.Valid;import java.security.Principal;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;

@RestController @RequestMapping("/api/intelligence")
public class IntelligenceController {
    private final IntelligenceService service;public IntelligenceController(IntelligenceService s){service=s;}
    @GetMapping("/availability")public ResponseEntity<Availability> availability(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.availability());}
    @GetMapping("/config")public ResponseEntity<Configuration> config(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.configuration());}
    @PostMapping("/coach")public ResponseEntity<Reply> coach(@Valid @RequestBody Request request,@RequestHeader("Idempotency-Key")String key,Principal member){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.respond(member.getName(),key,request));}
}
