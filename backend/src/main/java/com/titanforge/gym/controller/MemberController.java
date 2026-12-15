package com.titanforge.gym.controller;

import com.titanforge.gym.model.Member;
import com.titanforge.gym.model.Payment;
import com.titanforge.gym.repository.MemberRepository;
import com.titanforge.gym.repository.PaymentRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.MemberLifecycle lifecycle;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;
    @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.ObligationService obligations;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.repository.PaymentObligationRepository obligationRepository;
    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;

    public MemberController(MemberRepository memberRepository, PaymentRepository paymentRepository) {
        this.memberRepository = memberRepository;
        this.paymentRepository = paymentRepository;
    }

    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.ReportQueries reportQueries;
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    @GetMapping("/page") public com.titanforge.gym.service.ReportQueries.Page<Member> page(@RequestParam(defaultValue="")String query,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){return reportQueries.memberPage(query,page,size);}
    @GetMapping
    public List<Member> getAll() {
        var ids=tenancy.scopedMemberIds();return memberRepository.findAll().stream().filter(m->ids==null||ids.contains(m.getMemberId())).map(lifecycle::view).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Member> getOne(@PathVariable Integer id) {
        tenancy.requireMember(id);return memberRepository.findById(id)
                .map(lifecycle::view).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Member> search(@RequestParam String q) {
        var ids=tenancy.scopedMemberIds();return memberRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(q, q).stream().filter(m->ids==null||ids.contains(m.getMemberId())).map(lifecycle::view).toList();
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping
    public ResponseEntity<Member> create(@Valid @RequestBody Member member) {
        member.setGymId(tenancy.creationGym(member.getGymId()));tenancy.assertPackageAndTrainer(member.getMembershipId(),member.getTrainerId());tenancy.assertRecordConsistency(member.getGymId(),member.getMembershipId(),member.getTrainerId());lifecycle.validate(member);
        if(member.getMemberId()==null || member.getMemberId()<1) throw new com.titanforge.gym.exception.BusinessRuleException(400,"Enter a positive, unused member ID.");
        if(memberRepository.existsById(member.getMemberId())) throw new com.titanforge.gym.exception.BusinessRuleException(409,"This member ID already exists.");
        entityManager.persist(member);
        entityManager.flush();
        Member saved = member;
        return ResponseEntity.ok(saved);
    }

    @org.springframework.transaction.annotation.Transactional
    @PutMapping("/{id}")
    public ResponseEntity<Member> update(@PathVariable Integer id, @Valid @RequestBody Member member) {
        tenancy.requireMember(id);Member previous = memberRepository.lockById(id).orElse(null);
        if (previous == null) {
            return ResponseEntity.notFound().build();
        }
        tenancy.protectLinkedEmail(id,member.getEmail());obligations.validateActivation(previous,member,org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName());
        member.setGymId(previous.getGymId());tenancy.assertPackageAndTrainer(member.getMembershipId(),member.getTrainerId());tenancy.assertRecordConsistency(member.getGymId(),member.getMembershipId(),member.getTrainerId());lifecycle.validate(member);
        member.setMemberId(id);
        return ResponseEntity.ok(memberRepository.save(member));
    }

    @org.springframework.transaction.annotation.Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        tenancy.requireMember(id);if (memberRepository.lockById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if(obligationRepository.existsByMemberId(id))throw new com.titanforge.gym.exception.BusinessRuleException(409,"Members with obligations cannot be deleted. Mark the member Inactive instead.");
        // Preserve every financial record, including trashed payments.
        List<Payment> payments = paymentRepository.findByMemberId(id);
        if (!payments.isEmpty()) throw new com.titanforge.gym.exception.BusinessRuleException(409,"Members with payment history cannot be deleted. Mark the member Inactive instead.");

        memberRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}