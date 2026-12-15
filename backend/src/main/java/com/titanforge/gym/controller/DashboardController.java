package com.titanforge.gym.controller;

import com.titanforge.gym.dto.DashboardStats;
import com.titanforge.gym.model.Member;
import com.titanforge.gym.model.Membership;
import com.titanforge.gym.repository.MemberRepository;
import com.titanforge.gym.repository.MembershipRepository;
import com.titanforge.gym.repository.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.MemberLifecycle lifecycle;
    @org.springframework.beans.factory.annotation.Autowired private java.time.Clock clock;
    @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.ObligationService obligationService;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.BusinessReportingService reporting;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.ReportQueries reportQueries;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;
    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.repository.SubscriptionPaymentRepository platformPayments;
    private final PaymentRepository paymentRepository;

    public DashboardController(MemberRepository memberRepository,
                                MembershipRepository membershipRepository,
                                PaymentRepository paymentRepository) {
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly=true, isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    @GetMapping("/stats")
    public DashboardStats stats(jakarta.servlet.http.HttpServletResponse response, @RequestParam(required=false) LocalDate from, @RequestParam(required=false) LocalDate to) {
        response.setHeader("X-TitanForge-Business","4A");
        if(from!=null && to!=null && from.isAfter(to))throw new com.titanforge.gym.exception.BusinessRuleException(400,"The start date must not follow the end date.");
        var overview=reporting.overview(from,to);
        var params=reportQueries.parameters();String dates="";
        if(from!=null){dates+=" and payment_date>=:fromDate";params.addValue("fromDate",from);}
        if(to!=null){dates+=" and payment_date<=:toDate";params.addValue("toDate",to);}
        tenancy.addTenantParameter(params);var pending=reportQueries.one("select coalesce(sum(p.amount),0) amount from payment p where p.status='Pending' and (p.deleted=false or p.deleted is null)"+dates+tenancy.tenantBusinessMemberSql("p"),params);
        var platform=tenancy.tenantStaff()?Map.<String,Object>of("paid",java.math.BigDecimal.ZERO,"pending",java.math.BigDecimal.ZERO):reportQueries.one("select coalesce(sum(case when status='Paid' then amount else 0 end),0) paid,coalesce(sum(case when status='Pending' then amount else 0 end),0) pending from subscription_payment where 1=1"+dates,params);
        var dues=reportQueries.one("select coalesce(sum(agreed_amount),0) agreed,coalesce(sum(received),0) received from ("+com.titanforge.gym.service.ReportQueries.balanceSql()+") b where 1=1"+tenancy.tenantMemberSql("b"),params);
        var expired=reportQueries.one("select count(*) n from member m join membership g on g.membership_id=m.membership_id where m.status='Active' and "+com.titanforge.gym.service.ReportQueries.EXPIRY+"<=:today"+tenancy.memberFilter("m"),params);
        var ids=tenancy.scopedMemberIds();long memberCount=ids==null?memberRepository.count():ids.size();return new DashboardStats(memberCount,overview.activeGymMemberships(),((Number)expired.get("n")).longValue(),new java.math.BigDecimal(overview.collectedGymRevenue()),(java.math.BigDecimal)pending.get("amount"),(java.math.BigDecimal)platform.get("paid"),(java.math.BigDecimal)platform.get("pending"),(java.math.BigDecimal)dues.get("agreed"),(java.math.BigDecimal)dues.get("received"),new java.math.BigDecimal(overview.outstandingReceivables()));
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/expiry-check")
    public ResponseEntity<String> runExpiryCheck() {
        List<Member> expired = findExpiredActiveMembers();
        expired.forEach(m -> memberRepository.lockById(m.getMemberId()).ifPresent(locked -> {
            entityManager.refresh(locked,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            Membership plan=membershipRepository.findById(locked.getMembershipId()).orElse(null);
            if(plan!=null) entityManager.refresh(plan,jakarta.persistence.LockModeType.PESSIMISTIC_READ);
            if("Active".equals(locked.getStatus()) && plan!=null && locked.getJoinDate()!=null && plan.getDurationMonths()!=null && !LocalDate.now(clock).isBefore(locked.getJoinDate().plusMonths(plan.getDurationMonths()))) locked.setStatus("Inactive");
        }));
        // Locked managed entities are flushed atomically by the transaction.
        return ResponseEntity.ok(expired.size() + " member(s) had expired memberships and have been marked Inactive.");
    }

    private java.math.BigDecimal platformTotal(String status,LocalDate from,LocalDate to) {return platformPayments.findAll().stream().filter(p->status.equals(p.getStatus())).filter(p->(from==null&&to==null)||(p.getPaymentDate()!=null&&(from==null||!p.getPaymentDate().isBefore(from))&&(to==null||!p.getPaymentDate().isAfter(to)))).map(com.titanforge.gym.model.SubscriptionPayment::getAmount).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);}

    private java.math.BigDecimal total(String status,LocalDate from,LocalDate to) {
        return paymentRepository.findByStatus(status).stream().filter(p->!Boolean.TRUE.equals(p.getDeleted())).filter(p->(from==null&&to==null) || (p.getPaymentDate()!=null && (from==null||!p.getPaymentDate().isBefore(from)) && (to==null||!p.getPaymentDate().isAfter(to)))).map(p->p.getAmount()==null?java.math.BigDecimal.ZERO:p.getAmount()).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
    }

    private List<Member> findExpiredActiveMembers() {
        Map<Integer, Membership> plansById = membershipRepository.findAll().stream()
                .collect(Collectors.toMap(Membership::getMembershipId, m -> m));

        LocalDate today = LocalDate.now(clock);

        var ids=tenancy.scopedMemberIds();return memberRepository.findAllActive().stream()
                .filter(m -> ids==null||ids.contains(m.getMemberId()))
                .filter(m -> {
                    Membership plan = plansById.get(m.getMembershipId());
                    if (plan == null || m.getJoinDate() == null || plan.getDurationMonths() == null) return false;
                    LocalDate expiry = m.getJoinDate().plusMonths(plan.getDurationMonths());
                    return !today.isBefore(expiry);
                })
                .collect(Collectors.toList());
    }
}
