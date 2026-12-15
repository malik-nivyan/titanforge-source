package com.titanforge.gym.config;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.service.*;
import com.titanforge.gym.controller.CheckInController;
import com.titanforge.gym.dto.CheckInRequest;
import com.titanforge.gym.exception.BusinessRuleException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.*;
import org.springframework.test.context.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.mock.mockito.SpyBean;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("verification") @Import(BusinessIntegrationTest.Time.class)
class BusinessIntegrationTest {
 static final String DB="jdbc:h2:mem:business_"+UUID.randomUUID()+";MODE=MySQL;DB_CLOSE_DELAY=-1";
 static final AtomicInteger ids=new AtomicInteger(java.util.concurrent.ThreadLocalRandom.current().nextInt(1000000,1000000000));
 static final LocalDate TODAY=LocalDate.of(2026,11,29);
 @TestConfiguration static class Time {@Bean @Primary Clock fixedBusinessClock(){return Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(),ZoneOffset.UTC);}}
 @DynamicPropertySource static void config(DynamicPropertyRegistry r){
  boolean mysql="jdbc:mysql://127.0.0.1:3306/titanforge_business_verify_p4a_20261129?serverTimezone=UTC&sslMode=DISABLED".equals(System.getenv("TITANFORGE_PHASE4A_MYSQL_URL"));
  if(System.getenv("TITANFORGE_PHASE4A_MYSQL_URL")!=null&&!mysql)throw new IllegalStateException("Invalid disposable MySQL target");
  r.add("logging.level.root",()->"ERROR");r.add("logging.level.org.springframework",()->"ERROR");r.add("logging.level.org.hibernate",()->"ERROR");
  r.add("spring.datasource.url",()->mysql?System.getenv("TITANFORGE_PHASE4A_MYSQL_URL"):DB);r.add("spring.datasource.driver-class-name",()->mysql?"com.mysql.cj.jdbc.Driver":"org.h2.Driver");r.add("spring.datasource.username",()->mysql?System.getenv("TITANFORGE_PHASE4A_MYSQL_USERNAME"):"sa");r.add("spring.datasource.password",()->mysql?System.getenv("TITANFORGE_PHASE4A_MYSQL_PASSWORD"):"");
  r.add("spring.jpa.properties.hibernate.dialect",()->mysql?"org.hibernate.dialect.MySQLDialect":"org.hibernate.dialect.H2Dialect");r.add("spring.jpa.hibernate.ddl-auto",()->mysql?"validate":"create-drop");r.add("spring.sql.init.mode",()->"never");r.add("app.bootstrap.enabled",()->"false");r.add("app.auth.mode",()->"legacy");r.add("app.jwt.secret",()->UUID.randomUUID().toString()+UUID.randomUUID());r.add("spring.autoconfigure.exclude",()->"org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration");
 }
 @Autowired PlatformMemberRepository members;@Autowired MemberSubscriptionRepository subscriptions;@Autowired SubscriptionPlanRepository plans;
 @SpyBean SubscriptionPaymentRepository receipts;@Autowired PaymentRepository payments;@Autowired MemberRepository gymMembers;@Autowired MembershipRepository tiers;
 @Autowired SubscriptionService service;@Autowired PaymentService paymentService;@Autowired CheckInController visits;@Autowired CheckInRepository checkins;@Autowired GymRepository gyms;@Autowired MockMvc http;
 PlatformMember member;SubscriptionPlan paid,free;Gym gym;Integer legacy;
 @BeforeEach void fixtures(){member=newMember();paid=plan("12.35",1);free=plan("0.00",1);gym=gyms.save(Gym.builder().name("Isolated business gym").city("Test").build());legacy=ids.incrementAndGet();tiers.save(Membership.builder().membershipId(legacy).name("Test").durationMonths(1).fee(BigDecimal.ZERO).build());gymMembers.save(Member.builder().memberId(legacy).firstName("Test").lastName("Fixture").joinDate(TODAY).membershipId(legacy).status("Active").build());}
 PlatformMember newMember(){return members.save(PlatformMember.builder().fullName("Business Fixture").email(UUID.randomUUID()+"@example.invalid").passwordHash("isolated-unused-hash").joinedDate(TODAY).build());}
 SubscriptionPlan plan(String amount,int quota){return plans.save(SubscriptionPlan.builder().name("Isolated plan").monthlyFee(new BigDecimal(amount)).checkinsPerMonth(quota).build());}
 Payment payment(String amount,String status,LocalDate date){return Payment.builder().memberId(legacy).amount(new BigDecimal(amount)).status(status).paymentDate(date).paymentMethod("Cash").deleted(false).build();}
 com.titanforge.gym.dto.CheckInResult visit(String email,String key){CheckInRequest r=new CheckInRequest();r.setGymId(gym.getGymId());return visits.checkIn(r,()->email,key);}
 @Test void paidRequestsStayPendingAndDoNotGrantCheckins(){var pending=service.subscribe(member.getEmail(),paid.getPlanId());assertEquals("PendingPayment",pending.getStatus());assertEquals("Pending",pending.getPaymentStatus());assertEquals(0,subscriptions.findByMemberIdOrderBySubscriptionIdDesc(member.getMemberId()).stream().filter(service::eligible).count());assertEquals(403,assertThrows(BusinessRuleException.class,()->visit(member.getEmail(),null)).getStatus());}
 @Test void retryDoesNotDuplicatePendingAndExistingBenefitsRemain(){var active=service.subscribe(member.getEmail(),free.getPlanId());var pending=service.subscribe(member.getEmail(),paid.getPlanId());assertEquals(pending.getSubscriptionId(),service.subscribe(member.getEmail(),paid.getPlanId()).getSubscriptionId());assertEquals(active.getSubscriptionId(),service.status(member.getEmail()).getSubscriptionId());assertNotNull(service.status(member.getEmail()).getPendingRequest());}
 @Test void confirmationIsAtomicQuotedAndIdempotent(){var pending=service.subscribe(member.getEmail(),paid.getPlanId());paid.setMonthlyFee(new BigDecimal("99.00"));plans.save(paid);String reference=UUID.randomUUID().toString();var active=service.confirm(pending.getPaymentId(),reference,"Cash",TODAY,"isolated-staff");assertEquals("Active",active.getStatus());assertEquals(new BigDecimal("12.35"),active.getMonthlyFee());assertEquals(TODAY.plusMonths(1),active.getEndDate());assertEquals(active.getEndDate(),service.confirm(pending.getPaymentId(),reference,"Cash",TODAY,"isolated-staff").getEndDate());assertEquals(409,assertThrows(BusinessRuleException.class,()->service.confirm(pending.getPaymentId(),UUID.randomUUID().toString(),"Cash",TODAY,"staff")).getStatus());}
 @Test void cancellationRetainsPaymentAndOwnerCannotCancelAnotherMember(){var pending=service.subscribe(member.getEmail(),paid.getPlanId());var other=newMember();assertEquals(404,assertThrows(BusinessRuleException.class,()->service.cancel(other.getEmail(),pending.getSubscriptionId())).getStatus());service.cancel(member.getEmail(),pending.getSubscriptionId());assertEquals("Cancelled",receipts.findById(pending.getPaymentId()).orElseThrow().getStatus());assertEquals(409,assertThrows(BusinessRuleException.class,()->service.confirm(pending.getPaymentId(),UUID.randomUUID().toString(),"Cash",TODAY,"staff")).getStatus());}
 @Test void expiryExclusiveAndHistoricalNullEndRetainsBenefits(){var active=service.subscribe(member.getEmail(),free.getPlanId());var sub=subscriptions.findById(active.getSubscriptionId()).orElseThrow();sub.setEndDate(TODAY);subscriptions.save(sub);assertEquals("Expired",service.status(member.getEmail()).getStatus());assertEquals(403,assertThrows(BusinessRuleException.class,()->visit(member.getEmail(),null)).getStatus());sub.setEndDate(null);subscriptions.save(sub);assertEquals("Active",service.status(member.getEmail()).getStatus());}
 @Test void duplicatePaymentKeyReturnsOneRecordAndDifferentPayloadConflicts(){String key=UUID.randomUUID().toString();var one=paymentService.create(payment("0.10","Paid",TODAY),key);assertEquals(one.getPaymentId(),paymentService.create(payment("0.10","Paid",TODAY),key).getPaymentId());assertEquals(409,assertThrows(BusinessRuleException.class,()->paymentService.create(payment("0.11","Paid",TODAY),key)).getStatus());assertEquals(1,payments.findByMemberId(legacy).size());assertEquals(409,assertThrows(BusinessRuleException.class,()->paymentService.update(one.getPaymentId(),payment("0.20","Paid",TODAY))).getStatus());}
 @Test @WithMockUser(roles="STAFF") void revenueExcludesTrashAndUnpaidAndRespectsDateFilter() throws Exception {
  String url="/api/dashboard/stats?from=2001-02-03&to=2001-02-03";
  var before=new com.fasterxml.jackson.databind.ObjectMapper().readTree(http.perform(get(url)).andReturn().getResponse().getContentAsString());
  BigDecimal baselinePaid=before.path("paidRevenue").decimalValue(),baselinePending=before.path("pendingRevenue").decimalValue();
  LocalDate day=LocalDate.of(2001,2,3);var first=payments.save(payment("0.10","Paid",day));payments.save(payment("0.20","Paid",day));payments.save(payment("400.00","Failed",day));payments.save(payment("500.00","Cancelled",day));payments.save(payment("1.50","Pending",day));payments.save(payment("9.00","Paid",day.minusDays(1)));
  http.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.paidRevenue").value(baselinePaid.add(new BigDecimal("0.30")).doubleValue())).andExpect(jsonPath("$.pendingRevenue").value(baselinePending.add(new BigDecimal("1.50")).doubleValue()));
  paymentService.trash(first.getPaymentId(),true);http.perform(get(url)).andExpect(jsonPath("$.paidRevenue").value(baselinePaid.add(new BigDecimal("0.20")).doubleValue()));paymentService.trash(first.getPaymentId(),false);http.perform(get(url)).andExpect(jsonPath("$.paidRevenue").value(baselinePaid.add(new BigDecimal("0.30")).doubleValue()));
  http.perform(delete("/api/payments/"+first.getPaymentId()+"/permanent")).andExpect(status().isConflict());http.perform(delete("/api/members/"+legacy)).andExpect(status().isConflict());assertTrue(payments.existsById(first.getPaymentId()));
 }
 @Test @WithMockUser(roles="MEMBER") void memberCannotConfirmFinancialRequests() throws Exception {http.perform(get("/api/staff/subscription-payments")).andExpect(status().isForbidden());http.perform(post("/api/staff/subscription-payments/1/confirm").contentType("application/json").content("{}")).andExpect(status().isForbidden());}
 @Test @WithMockUser(roles="STAFF") void validationRejectsFractionalCentsAndMissingKey() throws Exception {String payload="{\"memberId\":"+legacy+",\"amount\":1.001,\"paymentDate\":\"2026-01-01\",\"paymentMethod\":\"Cash\",\"status\":\"Paid\"}";http.perform(post("/api/payments").contentType("application/json").content(payload)).andExpect(status().isBadRequest());http.perform(get("/api/dashboard/stats?from=2026-12-01&to=2026-01-01")).andExpect(status().isBadRequest());}
 @Test void failedReceiptWriteRollsBackSubscriptionReplacement(){var original=service.subscribe(member.getEmail(),free.getPlanId());var pending=service.subscribe(member.getEmail(),paid.getPlanId());doThrow(new org.springframework.dao.DataIntegrityViolationException("isolated failure")).when(receipts).saveAndFlush(any(SubscriptionPayment.class));assertThrows(org.springframework.dao.DataIntegrityViolationException.class,()->service.confirm(pending.getPaymentId(),UUID.randomUUID().toString(),"Cash",TODAY,"staff"));assertEquals("Active",subscriptions.findById(original.getSubscriptionId()).orElseThrow().getStatus());assertEquals("PendingPayment",subscriptions.findById(pending.getSubscriptionId()).orElseThrow().getStatus());assertEquals("Pending",receipts.findById(pending.getPaymentId()).orElseThrow().getStatus());}
 @Test void concurrentSubscribeCreatesOnlyOnePending() throws Exception {var results=parallel(()->service.subscribe(member.getEmail(),paid.getPlanId()).getSubscriptionId());assertEquals(results.get(0),results.get(1));assertEquals(1,subscriptions.findByMemberIdOrderBySubscriptionIdDesc(member.getMemberId()).size());}
 @Test void concurrentConfirmationDoesNotExtendOrDuplicate() throws Exception {var pending=service.subscribe(member.getEmail(),paid.getPlanId());String ref=UUID.randomUUID().toString();var results=parallel(()->service.confirm(pending.getPaymentId(),ref,"Cash",TODAY,"staff").getSubscriptionId());assertEquals(results.get(0),results.get(1));assertEquals(TODAY.plusMonths(1),service.status(member.getEmail()).getEndDate());}
 @Test void concurrentFinalQuotaAndRetryCountOnlyOnce() throws Exception {service.subscribe(member.getEmail(),free.getPlanId());var results=parallel(()->{try{visit(member.getEmail(),null);return 200;}catch(BusinessRuleException e){return e.getStatus();}});assertEquals(List.of(200,400),results.stream().sorted().toList());assertEquals(1,checkins.findByMemberIdOrderByCheckinTimeDesc(member.getMemberId()).size());}
 @Test void keyedCheckinRetryReturnsTheOriginalVisit(){service.subscribe(member.getEmail(),free.getPlanId());String key=UUID.randomUUID().toString();var first=visit(member.getEmail(),key);var retry=visit(member.getEmail(),key);assertEquals(first.getCheckinTime(),retry.getCheckinTime());assertEquals(first.getCheckinsPerMonth(),retry.getCheckinsPerMonth());assertEquals(1,checkins.findByMemberIdOrderByCheckinTimeDesc(member.getMemberId()).size());}
 @Test void allowedCorsIncludesIdempotencyHeaderAndRejectsUnknownOrigins() throws Exception {http.perform(options("/api/payments").header("Origin","http://localhost:5173").header("Access-Control-Request-Method","POST").header("Access-Control-Request-Headers","Idempotency-Key")).andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Headers",org.hamcrest.Matchers.containsString("Idempotency-Key")));http.perform(options("/api/payments").header("Origin","https://untrusted.example.invalid").header("Access-Control-Request-Method","POST")).andExpect(status().isForbidden());}
 @Test @WithMockUser(roles="STAFF") void explicitMemberIdsCreateWithoutOverwritingExistingRecords() throws Exception {
  int id=ids.incrementAndGet();String body="{\"memberId\":"+id+",\"firstName\":\"Create\",\"lastName\":\"Fixture\",\"status\":\"Inactive\"}";
  http.perform(post("/api/members").contentType("application/json").content(body)).andExpect(status().isOk());
  http.perform(post("/api/members").contentType("application/json").content(body.replace("Create","Overwrite"))).andExpect(status().isConflict());assertEquals("Create",gymMembers.findById(id).orElseThrow().getFirstName());
 }
 <T> List<T> parallel(Callable<T> work) throws Exception {ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch ready=new CountDownLatch(2),start=new CountDownLatch(1);Callable<T> run=()->{ready.countDown();if(!start.await(5,TimeUnit.SECONDS))throw new IllegalStateException();return work.call();};try{var a=pool.submit(run);var b=pool.submit(run);assertTrue(ready.await(5,TimeUnit.SECONDS));start.countDown();return List.of(a.get(15,TimeUnit.SECONDS),b.get(15,TimeUnit.SECONDS));}finally{pool.shutdownNow();}}
}
