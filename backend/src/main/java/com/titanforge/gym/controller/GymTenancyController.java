package com.titanforge.gym.controller;

import com.titanforge.gym.service.GymTenancyService;
import com.titanforge.gym.service.GymTenancyService.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/gym-tenancy")
public class GymTenancyController {
    public record StaffGrant(@NotNull @Size(max=50)List<@NotNull Integer> gymIds){}
    public record Assignment(@NotNull Integer gymId){}
    private final GymTenancyService tenancy;
    public GymTenancyController(GymTenancyService tenancy){this.tenancy=tenancy;}
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.MemberEmailVerification emailProof;
    @GetMapping("/admin/email-verifications")public List<com.titanforge.gym.service.MemberEmailVerification.Account> emailAccounts(@RequestParam(defaultValue="")String email){return emailProof.accounts(email);}
    @PostMapping("/admin/email-verifications/{accountId}/issue")public com.titanforge.gym.service.MemberEmailVerification.Delivery issueEmail(@PathVariable int accountId){return emailProof.issue(accountId);}
    @GetMapping("/members/{memberId}/link-request")public GymTenancyService.LinkState linkState(@PathVariable int memberId){return tenancy.linkState(memberId);}
    @GetMapping("/scope") public GymTenancyService.Scope scope(){return tenancy.scope();}
    @GetMapping("/admin/options") public GymTenancyService.AdminOptions options(){return tenancy.adminOptions();}
    @PutMapping("/admin/staff/{loginId}") public void staff(@PathVariable int loginId,@Valid @RequestBody StaffGrant request){tenancy.setStaffScopes(loginId,request.gymIds());}
    @PutMapping("/admin/members/{memberId}") public void member(@PathVariable int memberId,@Valid @RequestBody Assignment request){tenancy.assignRecord("member",memberId,request.gymId());}
    @PutMapping("/admin/packages/{membershipId}") public void membership(@PathVariable int membershipId,@Valid @RequestBody Assignment request){tenancy.assignRecord("membership",membershipId,request.gymId());}
    @PutMapping("/admin/trainers/{trainerId}") public void trainer(@PathVariable int trainerId,@Valid @RequestBody Assignment request){tenancy.assignRecord("trainer",trainerId,request.gymId());}
    @PostMapping("/members/{memberId}/link-request") public GymTenancyService.LinkStarted start(@PathVariable int memberId){return tenancy.startLink(memberId);}
}
