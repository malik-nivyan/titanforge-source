package com.titanforge.gym.controller;
import com.titanforge.gym.service.GymPaymentService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;
@RestController public class GymPaymentController {
 private final GymPaymentService service;public GymPaymentController(GymPaymentService service){this.service=service;}
 @ModelAttribute public void privateResponses(jakarta.servlet.http.HttpServletResponse response){response.setHeader("Cache-Control","no-store");}
 @GetMapping({"/api/member-gyms/payments/config","/api/gym-tenancy/payments/config"})public Object config(){return java.util.Map.of("enabled",service.enabled());}
 @GetMapping("/api/member-gyms/payments/instructions")public Object instructions(@RequestParam int gymId){return service.instructions(gymId);}
 @GetMapping("/api/member-gyms/payments/receivables")public Object receivables(@RequestParam int gymId){return service.receivables(gymId);}
 @GetMapping("/api/member-gyms/payments/submissions")public Object mine(){return service.mine();}
 @PostMapping("/api/member-gyms/payments/submissions")public void submit(@Valid @RequestBody GymPaymentService.Evidence body,@RequestHeader("Idempotency-Key")String key){service.submit(body,key);}
 @GetMapping("/api/gym-tenancy/payments/methods")public Object methods(@RequestParam int gymId){return java.util.Map.of("canConfigure",service.canConfigure(gymId),"methods",service.staffMethods(gymId));}
 @PutMapping("/api/gym-tenancy/payments/methods")public void configure(@RequestParam int gymId,@Valid @RequestBody GymPaymentService.Settings body){service.configure(gymId,body);}
 public record Grant(int loginId,boolean allow){}
 @PutMapping("/api/gym-tenancy/payments/owner")public void grant(@RequestParam int gymId,@RequestBody Grant grant){service.grant(gymId,grant.loginId(),grant.allow());}
 @GetMapping("/api/gym-tenancy/payments/audit")public Object audit(@RequestParam int gymId){return service.audits(gymId);}
 @GetMapping("/api/gym-tenancy/payments/submissions")public Object queue(@RequestParam int gymId){return service.queue(gymId);}
 @PostMapping("/api/gym-tenancy/payments/submissions/{id}/review")public Object review(@PathVariable long id,@Valid @RequestBody GymPaymentService.Review body){return service.review(id,body);}
}
