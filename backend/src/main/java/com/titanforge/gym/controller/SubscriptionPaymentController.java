package com.titanforge.gym.controller;
import com.titanforge.gym.dto.SubscriptionStatus;
import com.titanforge.gym.model.SubscriptionPayment;
import com.titanforge.gym.repository.SubscriptionPaymentRepository;
import com.titanforge.gym.service.SubscriptionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/staff/subscription-payments")
public class SubscriptionPaymentController {
 public record Confirmation(@NotBlank @Size(max=100) @Pattern(regexp="[A-Za-z0-9][A-Za-z0-9._/-]*") String receiptReference,@NotBlank @Size(max=80) String paymentMethod,@NotNull LocalDate paymentDate){}
 private final SubscriptionPaymentRepository payments; private final SubscriptionService service;
 public SubscriptionPaymentController(SubscriptionPaymentRepository p,SubscriptionService s){payments=p;service=s;}
 @GetMapping public List<SubscriptionPayment> list(){return payments.findAll();}
 @PostMapping("/{id}/confirm") public SubscriptionStatus confirm(@PathVariable Integer id,@Valid @RequestBody Confirmation c,Principal staff){return service.confirm(id,c.receiptReference(),c.paymentMethod(),c.paymentDate(),staff.getName());}
}
