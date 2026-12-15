package com.titanforge.gym.service;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.dto.ObligationView;
import com.titanforge.gym.exception.BusinessRuleException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
public class ObligationService {
    private final PaymentObligationRepository obligations;
    private final PaymentRepository payments;
    private final PaymentAuditRepository audits;
    private final MemberRepository members;
    private final MembershipRepository packages;
    private final MemberLifecycle lifecycle;
    private final Clock clock;
    @org.springframework.beans.factory.annotation.Autowired private GymTenancyService tenancy;
    @org.springframework.beans.factory.annotation.Autowired private ReportQueries reportQueries;
    @PersistenceContext private EntityManager entityManager;

    public ObligationService(PaymentObligationRepository o,PaymentRepository p,PaymentAuditRepository a,
            MemberRepository m,MembershipRepository g,MemberLifecycle l,Clock c) {
        obligations=o; payments=p; audits=a; members=m; packages=g; lifecycle=l; clock=c;
    }
    public static void key(String value) {
        try { if(value==null||!UUID.fromString(value).toString().equals(value))throw new IllegalArgumentException(); }
        catch(IllegalArgumentException e){throw new BusinessRuleException(400,"A valid Idempotency-Key UUID is required.");}
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public ObligationView create(Integer memberId,Integer packageId,String key,String actor) {
        key(key);tenancy.requireMember(memberId);tenancy.requirePackage(packageId);
        Member member=members.lockById(memberId).orElseThrow(()->new BusinessRuleException(400,"Choose an existing gym member."));
        PaymentObligation prior=obligations.findByRequestKey(key).orElse(null);
        if(prior!=null){
            if(!prior.getMemberId().equals(memberId)||!prior.getMembershipId().equals(packageId))throw new BusinessRuleException(409,"This request key belongs to another obligation.");
            return view(prior);
        }
        Membership pack=packages.findById(packageId).orElseThrow(()->new BusinessRuleException(400,"Choose an existing membership package."));
        entityManager.refresh(pack,LockModeType.PESSIMISTIC_READ);
        if(pack.getFee()==null||pack.getFee().signum()<=0||pack.getDurationMonths()==null||pack.getDurationMonths()<1)
            throw new BusinessRuleException(400,"This package is not available for paid dues.");
        for(PaymentObligation existing:obligations.findByMemberIdOrderByObligationIdDesc(memberId))
            if(existing.getMembershipId().equals(packageId)&&remaining(existing).signum()>0)return view(existing);
        PaymentObligation o=new PaymentObligation();
        o.setMemberId(memberId);o.setMembershipId(packageId);o.setMemberName(member.getFirstName()+" "+member.getLastName());
        o.setPackageName(pack.getName());o.setDurationMonths(pack.getDurationMonths());o.setAgreedAmount(pack.getFee());
        o.setCreatedDate(LocalDate.now(clock));o.setRequestKey(key);o.setCreatedBy(actor);
        obligations.saveAndFlush(o);audit(o,null,"OBLIGATION_CREATED",actor);return view(o);
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Payment record(Integer id,Integer memberId,String mode,BigDecimal amount,LocalDate date,String method,
            LocalDate expected,boolean verified,String key,String actor) {
        key(key);
        PaymentObligation identity=obligations.findById(id).orElseThrow(()->new BusinessRuleException(404,"Obligation not found."));
        tenancy.requireMember(identity.getMemberId());if(!identity.getMemberId().equals(memberId))throw new BusinessRuleException(409,"The obligation belongs to a different member.");
        members.lockById(memberId).orElseThrow(()->new BusinessRuleException(400,"Choose an existing member."));
        // All receipt writers (including trash/restore) serialize on the same obligation.
        PaymentObligation o=obligations.lockById(id).orElseThrow(()->new BusinessRuleException(404,"Obligation not found."));
        entityManager.refresh(o,LockModeType.PESSIMISTIC_WRITE);
        if(!o.getMemberId().equals(memberId))throw new BusinessRuleException(409,"The obligation belongs to a different member.");
        if(!verified)throw new BusinessRuleException(400,"Confirm that the funds were actually received before recording a receipt.");
        if(!Set.of("Full","Partial").contains(mode))throw new BusinessRuleException(400,"Choose Full or Partial payment.");
        if(date==null||date.isAfter(LocalDate.now(clock))||method==null||!Set.of("Cash","Card","Bank Transfer","Mobile Wallet").contains(method))
            throw new BusinessRuleException(400,"Choose a valid received date and payment method. Do not enter card details.");
        Payment prior=payments.findByRequestKey(key).orElse(null);
        if(prior!=null){
            BigDecimal requested="Full".equals(mode)&&amount==null?prior.getAmount():amount;
            if(!id.equals(prior.getObligationId())||!Objects.equals(prior.getPaymentDate(),date)||!Objects.equals(prior.getPaymentMethod(),method)||requested==null||requested.compareTo(prior.getAmount())!=0||!mode.equals(prior.getEntryMode())||!Objects.equals(expected,prior.getExpectedDate()))
                throw new BusinessRuleException(409,"This request key was used for different receipt details.");
            return prior;
        }
        BigDecimal balance=remaining(o);
        if(balance.signum()<=0)throw new BusinessRuleException(409,"This obligation is already fully paid.");
        BigDecimal received="Full".equals(mode)?balance:amount;
        if("Full".equals(mode)&&amount!=null&&amount.compareTo(balance)!=0)throw new BusinessRuleException(409,"The outstanding balance changed. Refresh the obligation before recording full payment.");
        if(received==null||received.signum()<=0||received.scale()>2||received.precision()-received.scale()>17)
            throw new BusinessRuleException(400,"Enter a positive amount with at most two decimal places.");
        if(received.compareTo(balance)>0)throw new BusinessRuleException(409,"The instalment exceeds the outstanding balance. Refresh and try again.");
        if("Partial".equals(mode)&&received.compareTo(balance)>=0)throw new BusinessRuleException(400,"Use Full payment to settle the remaining balance.");
        if("Partial".equals(mode)&&(expected==null||expected.isBefore(LocalDate.now(clock))))throw new BusinessRuleException(400,"Choose today or a future date for the remaining payment.");
        Payment p=Payment.builder().memberId(memberId).obligationId(id).amount(received).status("Paid")
                .paymentDate(date).paymentMethod(method).deleted(false).requestKey(key).reference(UUID.randomUUID().toString())
                .source("MANUAL").recordedBy(actor).entryMode(mode).expectedDate("Partial".equals(mode)?expected:null).build();
        payments.saveAndFlush(p);o.setExpectedDate("Partial".equals(mode)?expected:null);obligations.save(o);
        audit(o,p.getPaymentId(),"MANUAL_RECEIPT_VERIFIED",actor);return p;
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Payment trash(Integer paymentId,boolean deleted,String actor) {
        Payment initial=payments.findById(paymentId).orElseThrow(()->new BusinessRuleException(404,"Payment not found."));tenancy.requireMember(initial.getMemberId());
        members.lockById(initial.getMemberId()).orElseThrow(()->new BusinessRuleException(409,"Member no longer available."));
        PaymentObligation o=obligations.lockById(initial.getObligationId()).orElseThrow(()->new BusinessRuleException(404,"Obligation not found."));
        Payment p=payments.lockById(paymentId).orElseThrow();entityManager.refresh(p,LockModeType.PESSIMISTIC_WRITE);
        if(!"MANUAL".equals(p.getSource()))throw new BusinessRuleException(409,"Electronic transactions cannot be trashed or restored as manual receipts.");
        if(Boolean.TRUE.equals(p.getDeleted())==deleted)return p;
        if(!deleted&&p.getAmount().compareTo(remaining(o))>0)throw new BusinessRuleException(409,"Restoring this receipt would overpay the obligation. Review the replacement instalments first.");
        p.setDeleted(deleted);payments.saveAndFlush(p);audit(o,paymentId,deleted?"RECEIPT_TRASHED":"RECEIPT_RESTORED",actor);return p;
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public ObligationView due(Integer id,LocalDate date,String actor) {
        PaymentObligation o=obligations.lockById(id).orElseThrow(()->new BusinessRuleException(404,"Obligation not found."));tenancy.requireMember(o.getMemberId());
        if(remaining(o).signum()<=0)throw new BusinessRuleException(409,"Fully paid obligations do not have an outstanding due date.");
        if(date==null||date.isBefore(LocalDate.now(clock)))throw new BusinessRuleException(400,"Choose today or a future expected date.");
        o.setExpectedDate(date);obligations.save(o);audit(o,null,"EXPECTED_DATE_CHANGED",actor);return view(o);
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<ObligationView> list(){return reportQueries.obligations(10000);}
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public ObligationView get(Integer id){var o=obligations.findById(id).orElseThrow(()->new BusinessRuleException(404,"Obligation not found."));tenancy.requireMember(o.getMemberId());return view(o);}
    public record ReceiptDocument(ObligationView obligation,com.titanforge.gym.dto.ManualReceiptView payment,Instant issuedAt) {}
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public ReceiptDocument receipt(Integer id,Integer paymentId){
        PaymentObligation o=obligations.findById(id).orElseThrow(()->new BusinessRuleException(404,"Obligation not found."));
        Payment p=payments.findById(paymentId).orElseThrow(()->new BusinessRuleException(404,"Receipt not found."));tenancy.requireMember(o.getMemberId());
        if(!id.equals(p.getObligationId()))throw new BusinessRuleException(404,"Receipt does not belong to this obligation.");
        return new ReceiptDocument(view(o),com.titanforge.gym.dto.ManualReceiptView.of(p),clock.instant());
    }
    private BigDecimal collected(PaymentObligation o){return payments.findByObligationIdOrderByPaymentIdAsc(o.getObligationId()).stream().filter(p->!Boolean.TRUE.equals(p.getDeleted())&&"Paid".equals(p.getStatus())).map(Payment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);}
    private BigDecimal remaining(PaymentObligation o){return o.getAgreedAmount().subtract(collected(o));}
    private ObligationView view(PaymentObligation o){BigDecimal received=collected(o),balance=o.getAgreedAmount().subtract(received);
        String status=balance.signum()==0?"Fully paid":received.signum()==0?"Unpaid":"Partially paid";
        String access=members.findById(o.getMemberId()).map(lifecycle::view).map(Member::getEffectiveStatus).orElse("Unavailable");
        return new ObligationView(o.getObligationId(),o.getMemberId(),o.getMemberName(),o.getMembershipId(),o.getPackageName(),o.getDurationMonths(),o.getAgreedAmount(),received,balance,o.getCreatedDate(),o.getExpectedDate(),status,balance.signum()>0&&o.getExpectedDate()!=null&&o.getExpectedDate().isBefore(LocalDate.now(clock)),access);
    }
    public void audit(PaymentObligation o,Integer paymentId,String event,String actor){PaymentAudit a=new PaymentAudit();a.setObligationId(o.getObligationId());a.setPaymentId(paymentId);a.setEventType(event);a.setActor(actor);a.setOccurredAt(clock.instant());a.setExpectedDate(o.getExpectedDate());audits.saveAndFlush(a);}
    // Preserve the existing explicitly authorized staff activation workflow, but never bypass a new unpaid quote.
    public void validateActivation(Member before,Member after,String actor){
        boolean activating="Active".equals(after.getStatus())&&(!"Active".equals(before.getStatus())||!Objects.equals(before.getMembershipId(),after.getMembershipId())||!Objects.equals(before.getJoinDate(),after.getJoinDate()));
        if(!activating)return;
        List<PaymentObligation> matching=obligations.findByMemberIdOrderByObligationIdDesc(before.getMemberId()).stream().filter(o->Objects.equals(o.getMembershipId(),after.getMembershipId())).toList();
        if(matching.stream().anyMatch(o->remaining(o).signum()>0))throw new BusinessRuleException(409,"Fully verify the outstanding package payments before activating or renewing access.");
        boolean changesTerm=!Objects.equals(before.getJoinDate(),after.getJoinDate())||!Objects.equals(before.getMembershipId(),after.getMembershipId());
        if(changesTerm&&"Active".equals(lifecycle.view(before).getEffectiveStatus()))
            throw new BusinessRuleException(409,"Early renewal or a term change needs an approved unused-time policy. Current access was preserved.");
        if(!matching.isEmpty()){
            PaymentObligation funding=matching.stream().filter(o->!changesTerm||audits.findByObligationIdOrderByAuditIdAsc(o.getObligationId()).stream().noneMatch(a->"STAFF_ACCESS_ACTIVATED".equals(a.getEventType()))).findFirst()
                .orElseThrow(()->new BusinessRuleException(409,"This payment already funded an activation. Create and fully settle a new renewal obligation."));
            audit(funding,null,"STAFF_ACCESS_ACTIVATED",actor);
        }
    }
}
