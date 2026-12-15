package com.titanforge.gym.controller;
import com.titanforge.gym.model.Payment;
import com.titanforge.gym.repository.PaymentRepository;
import com.titanforge.gym.service.PaymentService;
import com.titanforge.gym.exception.BusinessRuleException;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/payments")
public class PaymentController {
 private final PaymentRepository payments; private final PaymentService service;
 @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;
 public PaymentController(PaymentRepository p,PaymentService s) {payments=p;service=s;}
 @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.ReportQueries reportQueries;
 @GetMapping("/capabilities") public java.util.Map<String,String> capabilities(HttpServletResponse response){response.setHeader("X-TitanForge-Business","4A");response.setHeader("X-TitanForge-Payments","4B");return java.util.Map.of("payments","4B","reports","5");}
 @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
 @GetMapping("/page") public com.titanforge.gym.service.ReportQueries.Page<com.titanforge.gym.service.ReportQueries.PaymentRow> page(@RequestParam(defaultValue="false")boolean trash,@RequestParam(defaultValue="")String query,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size,HttpServletResponse response){response.setHeader("X-TitanForge-Business","4A");return reportQueries.paymentPage(trash,query,page,size);}
 @GetMapping public List<Payment> getAll(HttpServletResponse response) { response.setHeader("X-TitanForge-Business","4A");response.setHeader("X-TitanForge-Payments","4B");var ids=tenancy.scopedMemberIds();return payments.findAll().stream().filter(p->!Boolean.TRUE.equals(p.getDeleted())&&(ids==null||ids.contains(p.getMemberId()))).toList(); }
 @GetMapping("/deleted") public List<Payment> deleted() { var ids=tenancy.scopedMemberIds();return payments.findAll().stream().filter(p->Boolean.TRUE.equals(p.getDeleted())&&(ids==null||ids.contains(p.getMemberId()))).toList(); }
 @GetMapping("/member/{id}") public List<Payment> member(@PathVariable Integer id) { tenancy.requireMember(id);return payments.findByMemberId(id).stream().filter(p->!Boolean.TRUE.equals(p.getDeleted())).toList(); }
 @PostMapping public Payment create(@Valid @RequestBody Payment p,@RequestHeader(value="Idempotency-Key",required=false) String key) {return service.create(p,key);}
 @PutMapping("/{id}") public Payment update(@PathVariable Integer id,@Valid @RequestBody Payment p) {return service.update(id,p);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Integer id) {service.trash(id,true);return ResponseEntity.noContent().build();}
 @PostMapping("/{id}/restore") public Payment restore(@PathVariable Integer id) {return service.trash(id,false);}
 @DeleteMapping("/{id}/permanent") public ResponseEntity<Void> permanent(@PathVariable Integer id) {throw new BusinessRuleException(409,"Financial history is retained. Use trash or restore instead.");}
}
