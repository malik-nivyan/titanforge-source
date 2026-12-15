package com.titanforge.gym.controller;

import com.titanforge.gym.model.SubscriptionPlan;
import com.titanforge.gym.repository.SubscriptionPlanRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Public-facing: anyone should be able to see plan pricing without logging in.
@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final SubscriptionPlanRepository planRepository;

    public PlanController(SubscriptionPlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping
    public List<SubscriptionPlan> getAll(jakarta.servlet.http.HttpServletResponse response) {
        response.setHeader("X-TitanForge-Business", "4A");
        response.setHeader("X-TitanForge-Workflow", "4C");
        return planRepository.findAll();
    }
}