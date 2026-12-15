package com.titanforge.gym.controller;
import com.titanforge.gym.service.MemberBillingService;import com.titanforge.gym.dto.MemberPaymentView;
import java.security.Principal;import java.util.List;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/subscriptions")
public class MemberBillingController {
 private final MemberBillingService service;public MemberBillingController(MemberBillingService s){service=s;}
 @GetMapping("/payments") public List<MemberPaymentView> history(Principal p){return service.history(p.getName());}
 @GetMapping("/receipts/{id}") public MemberPaymentView receipt(Principal p,@PathVariable Integer id){return service.receipt(p.getName(),id);}
 @GetMapping("/reminders") public List<String> reminders(Principal p){return service.reminders(p.getName());}
}
