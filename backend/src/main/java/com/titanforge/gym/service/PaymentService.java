package com.titanforge.gym.service;
import com.titanforge.gym.model.Payment;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.exception.BusinessRuleException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PaymentService {
 @org.springframework.beans.factory.annotation.Autowired private ObligationService obligations;
 private final PaymentRepository payments; private final MemberRepository members;
 @org.springframework.beans.factory.annotation.Autowired private GymTenancyService tenancy;
 public PaymentService(PaymentRepository p, MemberRepository m) { payments=p; members=m; }
 @Transactional public Payment create(Payment p, String key) {
  validate(p);tenancy.requireMember(p.getMemberId());
  try { if(key==null || !UUID.fromString(key).toString().equals(key)) throw new IllegalArgumentException(); }
  catch(IllegalArgumentException ex) { throw new BusinessRuleException(400,"A valid Idempotency-Key UUID is required."); }
  members.lockById(p.getMemberId()).orElseThrow(()->new BusinessRuleException(400,"Choose an existing member."));
  Payment prior=payments.findByRequestKey(key).orElse(null);
  if(prior!=null) { if(!same(prior,p)) throw new BusinessRuleException(409,"This request key was already used for a different payment."); return prior; }
  p.setObligationId(null);p.setReference(null);p.setSource(null);p.setRecordedBy(null);p.setEntryMode(null);p.setExpectedDate(null);
  p.setPaymentId(null); p.setRequestKey(key); p.setDeleted(false); return payments.saveAndFlush(p);
 }
 @Transactional public Payment update(Integer id, Payment p) {
  validate(p);
  Payment old=lock(id);tenancy.requireMember(old.getMemberId());tenancy.requireMember(p.getMemberId());
  if(old.getObligationId()!=null)throw new BusinessRuleException(409,"Instalment facts are immutable. Use the obligation history and audited trash/restore workflow.");
  if(old.getSource()!=null&&!"MANUAL".equals(old.getSource()))throw new BusinessRuleException(409,"Electronic receipts cannot be edited manually.");
  if(Boolean.TRUE.equals(old.getDeleted())) throw new BusinessRuleException(409,"Restore this payment before editing it.");
  if("Paid".equals(old.getStatus()) && !same(old,p)) throw new BusinessRuleException(409,"Collected payments are retained as recorded. Contact an administrator for a correction.");
  if(!old.getMemberId().equals(p.getMemberId())) throw new BusinessRuleException(409,"A payment cannot be reassigned to another member.");
  p.setPaymentId(id);p.setDeleted(old.getDeleted());p.setRequestKey(old.getRequestKey()); return payments.save(p);
 }
 @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED) public Payment trash(Integer id,boolean deleted) {
  Payment initial=payments.findById(id).orElseThrow(()->new BusinessRuleException(404,"Payment not found."));tenancy.requireMember(initial.getMemberId());
  if(initial.getObligationId()!=null)return obligations.trash(id,deleted,actor());
  Payment p=lock(id);if(p.getSource()!=null&&!"MANUAL".equals(p.getSource()))throw new BusinessRuleException(409,"Electronic transactions cannot be trashed as manual receipts.");
  p.setDeleted(deleted);return payments.save(p);
 }
 private String actor(){var a=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();return a==null?"internal":a.getName();}
 private void validate(Payment p) {
  if(p.getMemberId()==null || p.getAmount()==null || p.getAmount().signum()<=0 || p.getAmount().scale()>2 || p.getAmount().precision()-p.getAmount().scale()>17 || p.getPaymentDate()==null || p.getPaymentDate().isAfter(java.time.LocalDate.now(clock)) || p.getPaymentMethod()==null || p.getPaymentMethod().isBlank() || p.getPaymentMethod().length()>80 || p.getStatus()==null || !java.util.Set.of("Paid","Pending","Failed","Cancelled").contains(p.getStatus())) throw new BusinessRuleException(400,"Enter a valid member, positive amount with at most two decimal places, date, method and payment status.");
 }
 @org.springframework.beans.factory.annotation.Autowired private java.time.Clock clock;
 private Payment lock(Integer id) { return payments.lockById(id).orElseThrow(()->new BusinessRuleException(404,"Payment not found.")); }
 private boolean same(Payment a,Payment b) {return a.getMemberId().equals(b.getMemberId()) && a.getAmount().compareTo(b.getAmount())==0 && java.util.Objects.equals(a.getPaymentDate(),b.getPaymentDate()) && java.util.Objects.equals(a.getPaymentMethod(),b.getPaymentMethod()) && java.util.Objects.equals(a.getStatus(),b.getStatus());}
}
