package com.titanforge.gym.controller;
import com.titanforge.gym.service.EnrollmentService;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.web.bind.annotation.*;
@RestController public class EnrollmentController {
 public record Submit(@NotNull Integer gymId,@NotNull Integer membershipId){} public record Review(boolean approve,Integer memberId){}
 private final EnrollmentService service;public EnrollmentController(EnrollmentService service){this.service=service;}
 @GetMapping({"/api/member-gyms/enrollment/config","/api/gym-tenancy/enrollment/config"})public java.util.Map<String,Boolean> config(){return java.util.Map.of("enabled",service.enabled());}
 @GetMapping("/api/member-gyms/enrollment/packages")public Object packages(@RequestParam int gymId){return service.packages(gymId);}
 @GetMapping("/api/member-gyms/enrollment/requests")public Object mine(){return service.mine();}
 @PostMapping("/api/member-gyms/enrollment/requests")public void submit(@Valid @RequestBody Submit body){service.submit(body.gymId(),body.membershipId());}
 @GetMapping("/api/member-gyms/enrollment/cards")public Object cards(){return service.cards();}
 @GetMapping("/api/member-gyms/enrollment/balances")public Object balances(@RequestParam int gymId){return service.balances(gymId);}
 @GetMapping("/api/gym-tenancy/enrollment/requests")public Object staff(@RequestParam int gymId){return service.staffRequests(gymId);}
 @PostMapping("/api/gym-tenancy/enrollment/requests/{id}/review")public Object review(@PathVariable long id,@RequestBody Review body){return service.review(id,body.approve(),body.memberId());}
 @GetMapping("/api/gym-tenancy/enrollment/verify")public Object verify(@RequestParam int gymId,@RequestParam @Size(max=80)String cardId){return service.verify(gymId,cardId);}
}
