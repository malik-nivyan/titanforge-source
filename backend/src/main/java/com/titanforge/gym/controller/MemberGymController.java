package com.titanforge.gym.controller;

import com.titanforge.gym.service.GymTenancyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/member-gyms")
public class MemberGymController {
    public record Decision(@NotBlank @Size(min=8,max=8)String code){}
    private final GymTenancyService tenancy;
    public MemberGymController(GymTenancyService tenancy){this.tenancy=tenancy;}
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.MemberEmailVerification emailProof;
    public record EmailCode(@NotBlank @Size(min=12,max=12)String code){}
    @GetMapping("/email-verification")public com.titanforge.gym.service.MemberEmailVerification.Status emailStatus(){return emailProof.status();}
    @PostMapping("/email-verification/confirm")public org.springframework.http.ResponseEntity<Void> confirmEmail(@Valid @RequestBody EmailCode body){emailProof.confirm(body.code());return org.springframework.http.ResponseEntity.noContent().build();}
    @GetMapping("/me") public List<GymTenancyService.Association> associations(){return tenancy.associations();}
    @GetMapping("/{gymId}/payments")public List<GymTenancyService.GymPayment> payments(@PathVariable int gymId){return tenancy.myPayments(gymId);}
    @GetMapping("/link-requests") public List<GymTenancyService.LinkRequest> requests(){return tenancy.myRequests();}
    @PostMapping("/link-requests/{id}/accept") public org.springframework.http.ResponseEntity<Void> accept(@PathVariable long id,@Valid @RequestBody Decision body){tenancy.decide(id,body.code(),true);return org.springframework.http.ResponseEntity.noContent().build();}
    @PostMapping("/link-requests/{id}/reject") public org.springframework.http.ResponseEntity<Void> reject(@PathVariable long id){tenancy.decide(id,null,false);return org.springframework.http.ResponseEntity.noContent().build();}
}
