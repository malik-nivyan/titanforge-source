package com.titanforge.gym.controller;
import com.titanforge.gym.dto.*;
import com.titanforge.gym.service.SubscriptionService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/subscriptions")
public class SubscriptionController {
 private final SubscriptionService service;
 public SubscriptionController(SubscriptionService s){service=s;}
 @GetMapping("/me") public SubscriptionStatus status(Principal p){return service.status(p.getName());}
 @PostMapping("/subscribe") public SubscriptionStatus subscribe(@Valid @RequestBody SubscribeRequest r,Principal p){return service.subscribe(p.getName(),r.getPlanId());}
 @PostMapping("/renew") public SubscriptionStatus renew(@Valid @RequestBody SubscribeRequest r,Principal p){return service.renew(p.getName(),r.getPlanId());}
 @PostMapping("/cancel") public String cancel(@RequestParam(required=false) Integer subscriptionId,Principal p){service.cancel(p.getName(),subscriptionId);return "Subscription cancelled.";}
}
