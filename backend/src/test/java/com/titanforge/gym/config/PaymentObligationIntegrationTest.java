package com.titanforge.gym.config;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.service.*;
import com.titanforge.gym.exception.BusinessRuleException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("verification") @Import(BusinessIntegrationTest.Time.class)
class PaymentObligationIntegrationTest {
    static final String DB="jdbc:h2:mem:payments_"+UUID.randomUUID()+";MODE=MySQL;DB_CLOSE_DELAY=-1";
    static final String MYSQL="jdbc:mysql://127.0.0.1:3306/titanforge_payments_verify_p4b_20261129?serverTimezone=UTC&sslMode=DISABLED";
    static final LocalDate TODAY=LocalDate.of(2026,11,29);
    static final AtomicInteger IDS=new AtomicInteger(ThreadLocalRandom.current().nextInt(1000000,1000000000));
    @DynamicPropertySource static void config(DynamicPropertyRegistry r){
        String configured=System.getenv("TITANFORGE_PHASE4B_MYSQL_URL");boolean mysql=MYSQL.equals(configured);
        if(configured!=null&&!mysql)throw new IllegalStateException("Unsafe test datasource");
        r.add("spring.datasource.url",()->mysql?MYSQL:DB);r.add("spring.datasource.hikari.jdbc-url",()->mysql?MYSQL:DB);
        r.add("spring.datasource.driver-class-name",()->mysql?"com.mysql.cj.jdbc.Driver":"org.h2.Driver");
        r.add("spring.datasource.username",()->mysql?System.getenv("TITANFORGE_PHASE4B_MYSQL_USERNAME"):"sa");
        r.add("spring.datasource.password",()->mysql?System.getenv("TITANFORGE_PHASE4B_MYSQL_PASSWORD"):"");
        r.add("spring.jpa.properties.hibernate.dialect",()->mysql?"org.hibernate.dialect.MySQLDialect":"org.hibernate.dialect.H2Dialect");
        r.add("spring.jpa.hibernate.ddl-auto",()->mysql?"validate":"create-drop");r.add("spring.sql.init.mode",()->"never");r.add("app.bootstrap.enabled",()->"false");r.add("app.auth.mode",()->"legacy");r.add("app.jwt.secret",()->UUID.randomUUID().toString()+UUID.randomUUID());
        r.add("logging.level.root",()->"ERROR");r.add("logging.level.org.springframework",()->"ERROR");r.add("logging.level.org.hibernate",()->"ERROR");r.add("spring.autoconfigure.exclude",()->"org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration");
    }
    @Autowired ObligationService service;@Autowired PaymentService paymentService;@Autowired MemberRepository members;
    @Autowired MembershipRepository packages;@Autowired PaymentObligationRepository obligations;@Autowired PaymentRepository payments;
    @SpyBean PaymentAuditRepository audits;@Autowired MockMvc http;@Autowired DataSource dataSource;
    Member member;Membership pack;
    @BeforeEach void fixture() throws Exception {
        try(var c=dataSource.getConnection()){assertTrue(c.getMetaData().getURL().startsWith("jdbc:h2:mem:payments_")||c.getMetaData().getURL().equals(MYSQL));}
        int id=IDS.incrementAndGet();pack=packages.save(Membership.builder().membershipId(id).name("Actual fixture package").durationMonths(1).fee(new BigDecimal("3000.00")).build());
        member=members.save(Member.builder().memberId(id).firstName("Payment").lastName("Fixture").status("Inactive").membershipId(id).joinDate(TODAY).build());
    }
    String key(){return UUID.randomUUID().toString();}
    com.titanforge.gym.dto.ObligationView quote(){return service.create(member.getMemberId(),pack.getMembershipId(),key(),"isolated-staff");}
    Payment partial(Integer id,String amount,String key){return service.record(id,member.getMemberId(),"Partial",new BigDecimal(amount),TODAY,"Cash",TODAY.plusDays(7),true,key,"isolated-staff");}
    Payment full(Integer id){return service.record(id,member.getMemberId(),"Full",null,TODAY,"Bank Transfer",null,true,key(),"isolated-staff");}
    @Test void quoteSnapshotsBackendPriceAndReusesOutstandingObligation(){var o=quote();pack.setFee(new BigDecimal("4500.00"));pack.setName("Changed list price");packages.save(pack);assertEquals(o.obligationId(),quote().obligationId());assertEquals(new BigDecimal("3000.00"),service.get(o.obligationId()).agreedAmount());assertEquals("Actual fixture package",service.get(o.obligationId()).packageName());}
    @Test void fullPaymentSettlesWithoutAutomaticallyActivatingAccess(){var o=quote();Payment receipt=full(o.obligationId());var v=service.get(o.obligationId());assertEquals("Fully paid",v.status());assertEquals(0,v.remainingAmount().signum());assertEquals("Inactive",members.findById(member.getMemberId()).orElseThrow().getStatus());assertEquals("MANUAL",receipt.getSource());assertNotNull(receipt.getReference());}
    @Test void partialAndMultipleInstalmentsHaveOneObligation(){var o=quote();partial(o.obligationId(),"1000.10",key());assertEquals("1999.90",service.get(o.obligationId()).remainingAmount().toPlainString());partial(o.obligationId(),"499.90",key());var p=service.get(o.obligationId());assertEquals("1500.00",p.receivedAmount().toPlainString());assertEquals("Partially paid",p.status());assertEquals(TODAY.plusDays(7),p.expectedDate());full(o.obligationId());assertEquals("Fully paid",service.get(o.obligationId()).status());assertEquals(1,obligations.findByMemberIdOrderByObligationIdDesc(member.getMemberId()).size());}
    @Test void rejectsZeroNegativeFractionalAndOverBalanceAmounts(){var o=quote();for(String amount:List.of("0","-1","1.001","3000","3001"))assertThrows(BusinessRuleException.class,()->partial(o.obligationId(),amount,key()));assertEquals(0,service.get(o.obligationId()).receivedAmount().signum());}
    @Test void rejectsUnverifiedMismatchedMemberAndInvalidPackage(){var o=quote();assertEquals(400,assertThrows(BusinessRuleException.class,()->service.record(o.obligationId(),member.getMemberId(),"Full",null,TODAY,"Cash",null,false,key(),"staff")).getStatus());assertEquals(409,assertThrows(BusinessRuleException.class,()->service.record(o.obligationId(),member.getMemberId()+1,"Full",null,TODAY,"Cash",null,true,key(),"staff")).getStatus());assertThrows(BusinessRuleException.class,()->service.create(member.getMemberId(),Integer.MAX_VALUE,key(),"staff"));}
    @Test void duplicateRetryReturnsSameReceiptAndChangedPayloadConflicts(){var o=quote();String k=key();var first=partial(o.obligationId(),"1500.00",k);assertEquals(first.getPaymentId(),partial(o.obligationId(),"1500.00",k).getPaymentId());assertEquals(409,assertThrows(BusinessRuleException.class,()->partial(o.obligationId(),"1000.00",k)).getStatus());assertEquals(2,audits.findByObligationIdOrderByAuditIdAsc(o.obligationId()).size());}
    @Test void fullyPaidCannotCollectAgain(){var o=quote();full(o.obligationId());assertEquals(409,assertThrows(BusinessRuleException.class,()->full(o.obligationId())).getStatus());}
    @Test void trashRestoreRecomputesBalanceWithoutDeletingHistory(){var o=quote();var p=partial(o.obligationId(),"1500.00",key());paymentService.trash(p.getPaymentId(),true);assertEquals("Unpaid",service.get(o.obligationId()).status());paymentService.trash(p.getPaymentId(),false);assertEquals("Partially paid",service.get(o.obligationId()).status());assertEquals(1,payments.findByObligationIdOrderByPaymentIdAsc(o.obligationId()).size());assertEquals(4,audits.findByObligationIdOrderByAuditIdAsc(o.obligationId()).size());}
    @Test void restoreCannotOverpayAfterReplacementInstalments(){var o=quote();var p=full(o.obligationId());paymentService.trash(p.getPaymentId(),true);var replacement=partial(o.obligationId(),"1500.00",key());assertEquals(409,assertThrows(BusinessRuleException.class,()->paymentService.trash(p.getPaymentId(),false)).getStatus());paymentService.trash(replacement.getPaymentId(),true);paymentService.trash(p.getPaymentId(),false);assertEquals("Fully paid",service.get(o.obligationId()).status());}
    @Test void electronicReceiptCannotBeTrashedOrEdited(){var o=quote();var p=full(o.obligationId());p.setSource("ELECTRONIC");payments.save(p);assertEquals(409,assertThrows(BusinessRuleException.class,()->paymentService.trash(p.getPaymentId(),true)).getStatus());assertEquals(0,service.get(o.obligationId()).remainingAmount().signum());}
    @Test void appendAuditFailureRollsBackReceiptAndDueDate(){var o=quote();doThrow(new org.springframework.dao.DataIntegrityViolationException("isolated audit failure")).when(audits).saveAndFlush(any(PaymentAudit.class));assertThrows(org.springframework.dao.DataIntegrityViolationException.class,()->partial(o.obligationId(),"1500.00",key()));assertEquals(0,payments.findByObligationIdOrderByPaymentIdAsc(o.obligationId()).size());assertNull(service.get(o.obligationId()).expectedDate());}
    @Test void concurrentInstalmentsCannotOverpay()throws Exception{var o=quote();var results=parallel(()->{try{partial(o.obligationId(),"2000.00",key());return 200;}catch(BusinessRuleException e){return e.getStatus();}});assertEquals(List.of(200,409),results.stream().sorted().toList());assertEquals("1000.00",service.get(o.obligationId()).remainingAmount().toPlainString());}
    @Test void concurrentFullPaymentWithSameKeyCreatesOneReceipt()throws Exception{var o=quote();String k=key();var results=parallel(()->service.record(o.obligationId(),member.getMemberId(),"Full",null,TODAY,"Cash",null,true,k,"staff").getPaymentId());assertEquals(results.get(0),results.get(1));assertEquals(1,payments.findByObligationIdOrderByPaymentIdAsc(o.obligationId()).size());}
    @Test void dueDatesAndOverdueStatusAreAuthoritative(){var o=quote();assertThrows(BusinessRuleException.class,()->service.due(o.obligationId(),TODAY.minusDays(1),"staff"));service.due(o.obligationId(),TODAY,"staff");assertFalse(service.get(o.obligationId()).overdue());var stored=obligations.findById(o.obligationId()).orElseThrow();stored.setExpectedDate(TODAY.minusDays(1));obligations.save(stored);assertTrue(service.get(o.obligationId()).overdue());full(o.obligationId());assertFalse(service.get(o.obligationId()).overdue());}
    @Test @WithMockUser(roles="STAFF") void backendIgnoresClientPackagePriceAndStatus()throws Exception{String body="{\"memberId\":"+member.getMemberId()+",\"membershipId\":"+pack.getMembershipId()+",\"agreedAmount\":1,\"status\":\"Fully paid\"}";http.perform(post("/api/payment-obligations").header("Idempotency-Key",key()).contentType("application/json").content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.agreedAmount").value("3000.00")).andExpect(jsonPath("$.status").value("Unpaid"));}
    @Test @WithMockUser(roles="MEMBER") void memberCannotReadOrWritePrivateGymFinancialData()throws Exception{http.perform(get("/api/payment-obligations")).andExpect(status().isForbidden());http.perform(post("/api/payment-obligations").contentType("application/json").content("{}")).andExpect(status().isForbidden());}
    @Test void anonymousFinancialAccessIsRejected()throws Exception{http.perform(get("/api/payment-obligations")).andExpect(status().isUnauthorized());}
    @Test @WithMockUser(roles="STAFF") void partialAccessActivationBlockedUntilFullyVerified()throws Exception{var o=quote();partial(o.obligationId(),"1500.00",key());String body="{\"firstName\":\"Payment\",\"lastName\":\"Fixture\",\"status\":\"Active\",\"membershipId\":"+pack.getMembershipId()+",\"joinDate\":\"2026-11-29\"}";http.perform(put("/api/members/"+member.getMemberId()).contentType("application/json").content(body)).andExpect(status().isConflict());full(o.obligationId());http.perform(put("/api/members/"+member.getMemberId()).contentType("application/json").content(body)).andExpect(status().isOk());assertTrue(audits.findByObligationIdOrderByAuditIdAsc(o.obligationId()).stream().anyMatch(a->"STAFF_ACCESS_ACTIVATED".equals(a.getEventType())));}
    @Test @WithMockUser(roles="STAFF") void financialReportsCountOnlyCollectedInstalmentsAndDateFilters()throws Exception{var o=quote();var before=new com.fasterxml.jackson.databind.ObjectMapper().readTree(http.perform(get("/api/dashboard/stats")).andReturn().getResponse().getContentAsString());BigDecimal base=before.path("paidRevenue").decimalValue(),outstanding=before.path("outstandingReceivables").decimalValue();var p=partial(o.obligationId(),"1500.00",key());var after=new com.fasterxml.jackson.databind.ObjectMapper().readTree(http.perform(get("/api/dashboard/stats")).andReturn().getResponse().getContentAsString());assertEquals(0,base.add(new BigDecimal("1500.00")).compareTo(after.path("paidRevenue").decimalValue()));assertEquals(0,outstanding.subtract(new BigDecimal("1500.00")).compareTo(after.path("outstandingReceivables").decimalValue()));paymentService.trash(p.getPaymentId(),true);var restored=new com.fasterxml.jackson.databind.ObjectMapper().readTree(http.perform(get("/api/dashboard/stats")).andReturn().getResponse().getContentAsString());assertEquals(0,base.compareTo(restored.path("paidRevenue").decimalValue()));}
    @Test @WithMockUser(roles="STAFF") void financialHistoryPreventsMemberOrPackageDeletion()throws Exception{var o=quote();http.perform(delete("/api/members/"+member.getMemberId())).andExpect(status().isConflict());assertTrue(obligations.existsById(o.obligationId()));}
    @Test void receiptSnapshotIsExactAndCannotUseAnotherObligation(){var o=quote();var p=partial(o.obligationId(),"1500.00",key());var document=service.receipt(o.obligationId(),p.getPaymentId());assertEquals("1500.00",document.obligation().remainingAmount().toPlainString());assertEquals(p.getReference(),document.payment().reference());assertThrows(BusinessRuleException.class,()->service.receipt(Integer.MAX_VALUE,p.getPaymentId()));}
    <T> List<T> parallel(Callable<T> task)throws Exception{ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch ready=new CountDownLatch(2),go=new CountDownLatch(1);Callable<T> run=()->{ready.countDown();if(!go.await(5,TimeUnit.SECONDS))throw new IllegalStateException();return task.call();};try{var a=pool.submit(run);var b=pool.submit(run);assertTrue(ready.await(5,TimeUnit.SECONDS));go.countDown();return List.of(a.get(20,TimeUnit.SECONDS),b.get(20,TimeUnit.SECONDS));}finally{pool.shutdownNow();}}
}
