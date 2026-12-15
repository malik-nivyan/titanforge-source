package com.titanforge.gym.config;

import com.titanforge.gym.service.GymTenancyService;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Explicitly opt-in restored-copy authorization rehearsal. NEVER accepts dump. */
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("verification")
@EnabledIfEnvironmentVariable(named="TITANFORGE_6C1_REHEARSAL",matches="c143a362")
class Phase6C1RehearsalTest {
 static final String URL="jdbc:mysql://127.0.0.1:3306/titanforge_working_rehearsal_6c1_20261211_c143a362?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&preserveInstants=true&sslMode=DISABLED";
 @DynamicPropertySource static void config(DynamicPropertyRegistry r){
  r.add("spring.datasource.url",()->URL);r.add("spring.datasource.driver-class-name",()->"com.mysql.cj.jdbc.Driver");
  r.add("spring.datasource.username",()->System.getenv("TITANFORGE_VERIFY_DB_USERNAME"));r.add("spring.datasource.password",()->System.getenv("TITANFORGE_VERIFY_DB_PASSWORD"));
  r.add("spring.jpa.hibernate.ddl-auto",()->"validate");r.add("spring.sql.init.mode",()->"never");r.add("app.bootstrap.enabled",()->"false");
  r.add("app.auth.mode",()->"legacy");r.add("app.multigym.enabled",()->"true");r.add("app.intelligence.persistence-enabled",()->"false");
  r.add("app.jwt.secret",()->UUID.randomUUID().toString()+UUID.randomUUID());r.add("spring.autoconfigure.exclude",()->"org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration");
 }
 @Autowired MockMvc http;@Autowired JdbcTemplate jdbc;@Autowired GymTenancyService tenancy;@Autowired PlatformTransactionManager manager;
 String admin,staff;
 @BeforeEach void guard()throws Exception{
  try(var c=jdbc.getDataSource().getConnection()){assertEquals(URL,c.getMetaData().getURL());}
  assertEquals("Admin",jdbc.queryForObject("select Role from login where id=1",String.class));assertEquals("Staff",jdbc.queryForObject("select Role from login where id=2",String.class));
  admin=jdbc.queryForObject("select Username from login where id=1",String.class);staff=jdbc.queryForObject("select Username from login where id=2",String.class);
  assertEquals(0,jdbc.queryForObject("select count(*) from tf_gym_staff_scope",Integer.class));
 }
 @Test void approvedUnassignedPolicyIsSupportedWithoutHistoricalEdits(){
  assertEquals(7,jdbc.queryForObject("select count(*) from member where Gym_id is null",Integer.class));
  assertEquals(3,jdbc.queryForObject("select count(*) from membership where Gym_id is null",Integer.class));
  assertEquals(2,jdbc.queryForObject("select count(*) from trainer where Gym_id is null",Integer.class));
  assertEquals(List.of(103,105),jdbc.queryForList("select Member_id from member where Membership_id=2 order by Member_id",Integer.class));
  assertEquals(0,jdbc.queryForObject("select count(*) from tf_member_account_link",Integer.class));
 }
 @Test void unassignedStaffCannotReadFinancialOrHistoricalRecordsOrGrantAccess()throws Exception{
  for(String url:List.of("/api/members","/api/members/0","/api/memberships","/api/trainers","/api/payments","/api/payments/member/103","/api/payment-obligations","/api/business/reports/payments/page","/api/business/reports/payments.csv","/api/business/reports/payments.xlsx")){
   http.perform(get(url).with(user(staff).roles("STAFF"))).andExpect(status().isForbidden());
   http.perform(get(url).header("X-TitanForge-Gym-Id","1").with(user(staff).roles("STAFF"))).andExpect(status().isForbidden());
  }
  http.perform(get("/api/gym-tenancy/scope").with(user(staff).roles("STAFF"))).andExpect(status().isOk()).andExpect(jsonPath("$.gyms").isEmpty());
  http.perform(get("/api/gym-tenancy/admin/options").with(user(staff).roles("STAFF"))).andExpect(status().isForbidden());
  http.perform(post("/api/gym-tenancy/members/103/link-request").with(user(staff).roles("STAFF"))).andExpect(status().isForbidden());
  http.perform(put("/api/gym-tenancy/admin/staff/2").with(user(staff).roles("STAFF")).contentType("application/json").content("{\"gymIds\":[1]}")).andExpect(status().isForbidden());
 }
 @Test void platformAdministratorRetainsAllUnassignedRecordsAndReports()throws Exception{
  http.perform(get("/api/gym-tenancy/scope").with(user(admin).roles("ADMIN"))).andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(true)).andExpect(jsonPath("$.platformAdmin").value(true));
  http.perform(get("/api/gym-tenancy/admin/options").with(user(admin).roles("ADMIN"))).andExpect(status().isOk()).andExpect(jsonPath("$.members.length()").value(7)).andExpect(jsonPath("$.packages.length()").value(3)).andExpect(jsonPath("$.trainers.length()").value(5));
  for(String url:List.of("/api/members","/api/trainers","/api/memberships","/api/payments","/api/payment-obligations","/api/business/reports/payments/page","/api/business/reports/payments.csv","/api/business/reports/payments.xlsx"))http.perform(get(url).with(user(admin).roles("ADMIN"))).andExpect(status().isOk());
 }
 @Test void administratorCanAssignLaterAndGrantsDoNotExposeUnassignedRows()throws Exception{
  new TransactionTemplate(manager).executeWithoutResult(tx->{try{
   http.perform(put("/api/gym-tenancy/admin/packages/1").with(user(admin).roles("ADMIN")).contentType("application/json").content("{\"gymId\":1}")).andExpect(status().isOk());
   http.perform(put("/api/gym-tenancy/admin/members/104").with(user(admin).roles("ADMIN")).contentType("application/json").content("{\"gymId\":1}")).andExpect(status().isOk());
   http.perform(put("/api/gym-tenancy/admin/trainers/102").with(user(admin).roles("ADMIN")).contentType("application/json").content("{\"gymId\":1}")).andExpect(status().isOk());
   http.perform(put("/api/gym-tenancy/admin/staff/2").with(user(admin).roles("ADMIN")).contentType("application/json").content("{\"gymIds\":[1]}")).andExpect(status().isOk());
   http.perform(get("/api/members").with(user(staff).roles("STAFF"))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].memberId").value(104));
   http.perform(get("/api/members/103").with(user(staff).roles("STAFF"))).andExpect(status().isNotFound());
   http.perform(get("/api/memberships").with(user(staff).roles("STAFF"))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
  }catch(Exception e){throw new IllegalStateException("Restored-copy assignment rehearsal failed",e);}finally{tx.setRollbackOnly();}});
  assertEquals(0,jdbc.queryForObject("select count(*) from tf_gym_staff_scope",Integer.class));
  assertEquals(0,jdbc.queryForObject("select count(*) from member where Gym_id is not null",Integer.class));
  assertEquals(0,jdbc.queryForObject("select count(*) from membership where Gym_id is not null",Integer.class));
  assertNull(jdbc.queryForObject("select Gym_id from trainer where Trainer_id=102",Integer.class));
 }
}
