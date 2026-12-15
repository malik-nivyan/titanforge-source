package com.titanforge.gym.service;
import com.titanforge.gym.dto.MemberPaymentView;
import com.titanforge.gym.model.*;import com.titanforge.gym.repository.*;
import com.titanforge.gym.exception.BusinessRuleException;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;import java.time.*;import java.util.*;
@Service
public class MemberBillingService {
 private final PlatformMemberRepository members;private final MemberSubscriptionRepository subscriptions;
 private final SubscriptionPaymentRepository payments;private final SubscriptionPlanRepository plans;
 private final SubscriptionService lifecycle;private final Clock clock;
 public MemberBillingService(PlatformMemberRepository m,MemberSubscriptionRepository s,SubscriptionPaymentRepository p,SubscriptionPlanRepository g,SubscriptionService l,Clock c){members=m;subscriptions=s;payments=p;plans=g;lifecycle=l;clock=c;}
 private PlatformMember owner(String email){return members.findByEmail(email).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));}
 @Transactional(readOnly=true) public List<MemberPaymentView> history(String email){return payments.findByMemberIdOrderByPaymentIdDesc(owner(email).getMemberId()).stream().map(this::view).toList();}
 @Transactional(readOnly=true) public MemberPaymentView receipt(String email,Integer id){var m=owner(email);var p=payments.findById(id).filter(row->m.getMemberId().equals(row.getMemberId())).orElseThrow(()->new BusinessRuleException(404,"Receipt not found."));if(!"Paid".equals(p.getStatus()))throw new BusinessRuleException(409,"A verified receipt is available only after payment confirmation.");return view(p);}
 @Transactional(readOnly=true) public List<String> reminders(String email){var m=owner(email);LocalDate today=LocalDate.now(clock);List<String> result=new ArrayList<>();var all=subscriptions.findByMemberIdOrderBySubscriptionIdDesc(m.getMemberId());boolean hasActive=all.stream().anyMatch(lifecycle::eligible);for(var s:all){
  if(lifecycle.eligible(s)&&s.getEndDate()!=null&&!s.getEndDate().isAfter(today.plusDays(14)))result.add("Your membership expires on "+s.getEndDate()+". Renewal is available after expiry; no unused days will be removed.");
  if(!hasActive&&s==all.get(0)&&"Active".equals(s.getStatus())&&s.getEndDate()!=null&&!today.isBefore(s.getEndDate()))result.add("A membership expired on "+s.getEndDate()+". Renew a plan before checking in.");
 }
 long pending=payments.findByMemberIdOrderByPaymentIdDesc(m.getMemberId()).stream().filter(p->"Pending".equals(p.getStatus())).count();if(pending>0)result.add(pending+" payment request(s) await staff confirmation. Unverified payment does not grant new access.");return result.stream().distinct().toList();}
 private MemberPaymentView view(SubscriptionPayment p){var sub=subscriptions.findById(p.getSubscriptionId()).filter(s->p.getMemberId().equals(s.getMemberId())).orElseThrow(()->new BusinessRuleException(409,"Payment relationship needs staff review."));var plan=plans.findById(sub.getPlanId()).orElse(null);boolean paid="Paid".equals(p.getStatus());String status="Active".equals(sub.getStatus())&&!lifecycle.eligible(sub)?"Expired":sub.getStatus();return new MemberPaymentView(p.getPaymentId(),sub.getSubscriptionId(),plan==null?"Unavailable plan":plan.getName(),p.getAmount(),paid?p.getAmount():BigDecimal.ZERO,"Pending".equals(p.getStatus())?p.getAmount():BigDecimal.ZERO,p.getStatus(),paid?p.getPaymentDate():null,paid?p.getPaymentMethod():null,paid?p.getReceiptReference():null,sub.getStartDate(),sub.getEndDate(),status);}
}
