package com.titanforge.gym.controller;
import com.titanforge.gym.service.ObligationService;
import com.titanforge.gym.dto.ObligationView;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.exception.BusinessRuleException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.security.Principal;
import java.util.*;
import org.springframework.web.bind.annotation.*;

/** Existing /api/** staff rules apply; no member or anonymous financial access. */
@RestController @RequestMapping("/api/payment-obligations")
public class ObligationController {
    public record Quote(@NotNull Integer memberId,@NotNull Integer membershipId) {}
    public record Instalment(@NotNull Integer memberId,@NotBlank String mode,BigDecimal amount,@NotNull LocalDate paymentDate,
            @NotBlank String paymentMethod,LocalDate expectedDate,boolean verified) {}
    public record Due(@NotNull LocalDate expectedDate) {}
    public record PackageView(Integer membershipId,String name,Integer durationMonths,@com.fasterxml.jackson.annotation.JsonFormat(shape=com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING) BigDecimal fee) {}
    @org.springframework.beans.factory.annotation.Autowired private MembershipRepository packages;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;
    @GetMapping("/packages") public List<PackageView> packages(){var ids=tenancy.scopedPackageIds();return packages.findAll().stream().filter(p->ids==null||ids.contains(p.getMembershipId())).map(p->new PackageView(p.getMembershipId(),p.getName(),p.getDurationMonths(),p.getFee())).toList();}
    @GetMapping("/{id}/receipts/{paymentId}") public ObligationService.ReceiptDocument receipt(@PathVariable Integer id,@PathVariable Integer paymentId){return service.receipt(id,paymentId);}
    private final ObligationService service;private final PaymentRepository payments;private final PaymentAuditRepository audits;
    public ObligationController(ObligationService s,PaymentRepository p,PaymentAuditRepository a){service=s;payments=p;audits=a;}
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.ReportQueries reportQueries;
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    @GetMapping("/page") public com.titanforge.gym.service.ReportQueries.Page<ObligationView> page(@RequestParam(defaultValue="All")String status,@RequestParam(defaultValue="")String query,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){return reportQueries.obligationPage(status,query,page,size);}
    @GetMapping public List<ObligationView> list(){return service.list();}
    @GetMapping("/{id}") public ObligationView get(@PathVariable Integer id){return service.get(id);}
    @PostMapping public ObligationView create(@Valid @RequestBody Quote q,@RequestHeader("Idempotency-Key") String key,Principal p){return service.create(q.memberId(),q.membershipId(),key,p.getName());}
    @PostMapping("/{id}/instalments") public com.titanforge.gym.dto.ManualReceiptView record(@PathVariable Integer id,@Valid @RequestBody Instalment r,@RequestHeader("Idempotency-Key") String key,Principal p){return com.titanforge.gym.dto.ManualReceiptView.of(service.record(id,r.memberId(),r.mode(),r.amount(),r.paymentDate(),r.paymentMethod(),r.expectedDate(),r.verified(),key,p.getName()));}
    @PutMapping("/{id}/due-date") public ObligationView due(@PathVariable Integer id,@Valid @RequestBody Due d,Principal p){return service.due(id,d.expectedDate(),p.getName());}
    @GetMapping("/{id}/history/page") public com.titanforge.gym.service.ReportQueries.Page<com.titanforge.gym.dto.ManualReceiptView> historyPage(@PathVariable Integer id,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){com.titanforge.gym.service.ReportQueries.bounds(page,size);service.get(id);var result=payments.findByObligationId(id,org.springframework.data.domain.PageRequest.of(page,size,org.springframework.data.domain.Sort.by("paymentId")));return new com.titanforge.gym.service.ReportQueries.Page<>(result.getContent().stream().map(com.titanforge.gym.dto.ManualReceiptView::of).toList(),result.getTotalElements(),page,size,result.getTotalPages());}
    @GetMapping("/{id}/audit/page") public com.titanforge.gym.service.ReportQueries.Page<PaymentAudit> auditPage(@PathVariable Integer id,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){com.titanforge.gym.service.ReportQueries.bounds(page,size);service.get(id);var result=audits.findByObligationId(id,org.springframework.data.domain.PageRequest.of(page,size,org.springframework.data.domain.Sort.by("auditId")));return new com.titanforge.gym.service.ReportQueries.Page<>(result.getContent(),result.getTotalElements(),page,size,result.getTotalPages());}
    @GetMapping("/{id}/history") public List<com.titanforge.gym.dto.ManualReceiptView> history(@PathVariable Integer id){service.get(id);return payments.findByObligationIdOrderByPaymentIdAsc(id).stream().map(com.titanforge.gym.dto.ManualReceiptView::of).toList();}
    @GetMapping("/{id}/audit") public List<PaymentAudit> audit(@PathVariable Integer id){service.get(id);return audits.findByObligationIdOrderByAuditIdAsc(id);}
}
