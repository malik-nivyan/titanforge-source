package com.titanforge.gym.controller;

import com.titanforge.gym.model.Membership;
import com.titanforge.gym.repository.MembershipRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.repository.MemberRepository members;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;
    @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.repository.PaymentObligationRepository obligationRepository;
    private final MembershipRepository membershipRepository;

    public MembershipController(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @GetMapping("/page") public com.titanforge.gym.service.ReportQueries.Page<Membership> page(@RequestParam(defaultValue="")String query,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){var ids=tenancy.scopedPackageIds();if(ids==null)return com.titanforge.gym.service.AdministrativeSearch.page(membershipRepository,java.util.List.of("membershipId","name","durationMonths","fee"),"membershipId",query,page,size);com.titanforge.gym.service.ReportQueries.bounds(page,size);if(query.length()>150)throw new com.titanforge.gym.exception.BusinessRuleException(400,"Search must be at most 150 characters.");var rows=membershipRepository.findAllById(ids).stream().filter(m->m.getName().toLowerCase(java.util.Locale.ROOT).contains(query.toLowerCase(java.util.Locale.ROOT))).sorted(java.util.Comparator.comparing(Membership::getMembershipId)).toList();int start=Math.min(rows.size(),page*size),end=Math.min(rows.size(),start+size);return new com.titanforge.gym.service.ReportQueries.Page<>(rows.subList(start,end),rows.size(),page,size,(rows.size()+size-1)/size);}
    @GetMapping
    public List<Membership> getAll() {
        var ids=tenancy.scopedPackageIds();return membershipRepository.findAll().stream().filter(m->ids==null||ids.contains(m.getMembershipId())).toList();
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping
    public ResponseEntity<Membership> create(@Valid @RequestBody Membership membership) {
        membership.setGymId(tenancy.creationGym(membership.getGymId()));if(membership.getMembershipId()==null || membershipRepository.existsById(membership.getMembershipId()))throw new com.titanforge.gym.exception.BusinessRuleException(409,"Choose a new membership ID.");
        entityManager.persist(membership);
        entityManager.flush();
        return ResponseEntity.ok(membership);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Membership> update(@PathVariable Integer id, @Valid @RequestBody Membership membership) {
        tenancy.requirePackage(id);if (!membershipRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        membership.setGymId(membershipRepository.findById(id).orElseThrow().getGymId());membership.setMembershipId(id);
        return ResponseEntity.ok(membershipRepository.save(membership));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!membershipRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if(obligationRepository.existsByMembershipId(id))throw new com.titanforge.gym.exception.BusinessRuleException(409,"This package has financial history and cannot be deleted.");
        if(members.existsByMembershipId(id))throw new com.titanforge.gym.exception.BusinessRuleException(409,"This membership is used by existing members and cannot be deleted.");
        membershipRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
