package com.titanforge.gym.service;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.dto.SubscriptionStatus;
import com.titanforge.gym.exception.BusinessRuleException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
@Service
public class SubscriptionService {
 private final PlatformMemberRepository members; private final MemberSubscriptionRepository subscriptions;
 private final SubscriptionPlanRepository plans; private final SubscriptionPaymentRepository payments; private final Clock clock;
 public SubscriptionService(PlatformMemberRepository m,MemberSubscriptionRepository s,SubscriptionPlanRepository p,SubscriptionPaymentRepository r,Clock c){members=m;subscriptions=s;plans=p;payments=r;clock=c;}
 public boolean eligible(MemberSubscription sub) { LocalDate today=LocalDate.now(clock);return "Active".equals(sub.getStatus()) && !sub.getStartDate().isAfter(today) && (sub.getEndDate()==null || today.isBefore(sub.getEndDate())); }
 @Transactional(readOnly=true) public SubscriptionStatus status(String email) {
  PlatformMember m=members.findByEmail(email).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));
  List<MemberSubscription> all=subscriptions.findByMemberIdOrderBySubscriptionIdDesc(m.getMemberId());
  MemberSubscription active=all.stream().filter(this::eligible).findFirst().orElse(null);
  MemberSubscription pending=all.stream().filter(s->"PendingPayment".equals(s.getStatus())).findFirst().orElse(null);
  if(active!=null) {SubscriptionStatus status=view(active);if(pending!=null) return withPending(status,view(pending));return status;}
  return pending!=null?view(pending):all.isEmpty()?null:view(all.get(0));
 }
 private SubscriptionStatus withPending(SubscriptionStatus s,SubscriptionStatus p){return new SubscriptionStatus(s.getSubscriptionId(),s.getPlanId(),s.getPlanName(),s.getMonthlyFee(),s.getCheckinsPerMonth(),s.getStartDate(),s.getStatus(),s.getEndDate(),s.getPaymentId(),s.getPaymentStatus(),p);}
 @Transactional public SubscriptionStatus subscribe(String email,Integer planId) {
  PlatformMember m=members.lockByEmail(email).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));
  SubscriptionPlan plan=plans.findById(planId).orElseThrow(()->new BusinessRuleException(400,"That plan does not exist."));
  List<MemberSubscription> all=subscriptions.findByMemberIdOrderBySubscriptionIdDesc(m.getMemberId());
  for(MemberSubscription sub:all) if("PendingPayment".equals(sub.getStatus())) {if(sub.getPlanId().equals(planId))return view(sub);throw new BusinessRuleException(409,"Cancel your pending request before choosing a different plan.");}
  for(MemberSubscription sub:all) if(eligible(sub)&&sub.getPlanId().equals(planId))return view(sub);
  if(plan.getMonthlyFee()==null || plan.getMonthlyFee().signum()<0)throw new BusinessRuleException(409,"This plan is unavailable. Please contact the gym.");
  boolean free=plan.getMonthlyFee().signum()==0;
  MemberSubscription sub=MemberSubscription.builder().memberId(m.getMemberId()).planId(planId).startDate(LocalDate.now(clock)).status(free?"Active":"PendingPayment").endDate(free?LocalDate.now(clock).plusMonths(1):null).build();
  if(free)closeActive(all);
  subscriptions.saveAndFlush(sub);
  if(!free){SubscriptionPayment payment=new SubscriptionPayment();payment.setMemberId(m.getMemberId());payment.setSubscriptionId(sub.getSubscriptionId());payment.setAmount(plan.getMonthlyFee());payment.setStatus("Pending");payments.saveAndFlush(payment);}
  return view(sub);
 }
 @Transactional public SubscriptionStatus renew(String email,Integer planId) {
  PlatformMember m=members.lockByEmail(email).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));
  if(subscriptions.findByMemberIdOrderBySubscriptionIdDesc(m.getMemberId()).stream().anyMatch(this::eligible))
   throw new BusinessRuleException(409,"Early renewal is not available. Your current access remains unchanged; renew after expiry or cancellation.");
  return subscribe(email,planId);
 }
 @Transactional public void cancel(String email,Integer id) {
  PlatformMember m=members.lockByEmail(email).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));
  List<MemberSubscription> all=subscriptions.findByMemberIdOrderBySubscriptionIdDesc(m.getMemberId());
  MemberSubscription sub=all.stream().filter(s->id==null?(eligible(s)||"PendingPayment".equals(s.getStatus())):s.getSubscriptionId().equals(id)).findFirst().orElseThrow(()->new BusinessRuleException(404,"Subscription not found."));
  if(!"Cancelled".equals(sub.getStatus())){sub.setStatus("Cancelled");if(sub.getEndDate()==null||sub.getEndDate().isAfter(LocalDate.now(clock)))sub.setEndDate(LocalDate.now(clock));subscriptions.save(sub);payments.findBySubscriptionId(sub.getSubscriptionId()).filter(p->"Pending".equals(p.getStatus())).ifPresent(p->{p.setStatus("Cancelled");payments.save(p);});}
 }
 @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED) public SubscriptionStatus confirm(Integer id,String reference,String method,LocalDate date,String staff) {
  SubscriptionPayment initial=payments.findById(id).orElseThrow(()->new BusinessRuleException(404,"Payment request not found."));
  members.lockById(initial.getMemberId()).orElseThrow(()->new BusinessRuleException(409,"Member no longer available."));
  // Refresh after the owner lock: concurrent confirmations must observe committed state.
  entityManager.refresh(initial,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
  if("Paid".equals(initial.getStatus())){if(reference.equals(initial.getReceiptReference()))return view(subscriptions.findById(initial.getSubscriptionId()).orElseThrow());throw new BusinessRuleException(409,"This payment has already been confirmed.");}
  if(!"Pending".equals(initial.getStatus()))throw new BusinessRuleException(409,"Only pending payments can be confirmed.");
  if(date.isAfter(LocalDate.now(clock)))throw new BusinessRuleException(400,"Payment date cannot be in the future.");
  if(payments.existsByReceiptReference(reference))throw new BusinessRuleException(409,"This receipt reference has already been recorded.");
  MemberSubscription sub=subscriptions.findById(initial.getSubscriptionId()).orElseThrow();
  if(!"PendingPayment".equals(sub.getStatus()))throw new BusinessRuleException(409,"This subscription is no longer pending.");
  closeActive(subscriptions.findByMemberIdOrderBySubscriptionIdDesc(sub.getMemberId()));
  initial.setStatus("Paid");initial.setReceiptReference(reference);initial.setPaymentMethod(method);initial.setPaymentDate(date);initial.setConfirmedBy(staff);payments.saveAndFlush(initial);
  sub.setStatus("Active");sub.setStartDate(LocalDate.now(clock));sub.setEndDate(LocalDate.now(clock).plusMonths(1));subscriptions.saveAndFlush(sub);return view(sub);
 }
 @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;
 private void closeActive(List<MemberSubscription> all){for(MemberSubscription old:all)if("Active".equals(old.getStatus())){old.setStatus(eligible(old)?"Cancelled":"Expired");if(old.getEndDate()==null||old.getEndDate().isAfter(LocalDate.now(clock)))old.setEndDate(LocalDate.now(clock));subscriptions.save(old);}}
 private SubscriptionStatus view(MemberSubscription sub){SubscriptionPlan plan=plans.findById(sub.getPlanId()).orElse(null);SubscriptionPayment pay=payments.findBySubscriptionId(sub.getSubscriptionId()).orElse(null);return new SubscriptionStatus(sub.getSubscriptionId(),sub.getPlanId(),plan==null?"Unavailable plan":plan.getName(),pay!=null?pay.getAmount():plan==null?null:plan.getMonthlyFee(),plan==null?null:plan.getCheckinsPerMonth(),sub.getStartDate(),"Active".equals(sub.getStatus())&&!eligible(sub)?"Expired":sub.getStatus(),sub.getEndDate(),pay==null?null:pay.getPaymentId(),pay==null?null:pay.getStatus(),null);}
}
