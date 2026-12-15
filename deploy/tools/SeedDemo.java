import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Explicit, synthetic fresh-install CLI. Not an application startup bean. */
public class SeedDemo {
 static String required(String name){String v=System.getenv(name);if(v==null||v.isBlank())throw new IllegalArgumentException("Missing demo configuration");return v;}
 static String secret(String name)throws Exception{return Files.readString(Path.of(required(name))).strip();}
 static int insert(Connection c,String sql,Object...values)throws Exception{try(var p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){for(int i=0;i<values.length;i++)p.setObject(i+1,values[i]);p.executeUpdate();try(var k=p.getGeneratedKeys()){return k.next()?k.getInt(1):0;}}}
 public static void main(String[] args) {
  try {
   String url=required("TITANFORGE_DB_URL");
   if(!url.matches("jdbc:mysql://[^/]+/titanforge(?:_portfolio_verify_[0-9]{8})?\\?.*"))throw new IllegalStateException("Only a separately named fresh portfolio database is allowed");
   String password=secret("TITANFORGE_DEMO_PASSWORD_FILE");
   if(password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException("Demo password outside supported bounds");
   try(var c=DriverManager.getConnection(url,required("TITANFORGE_DB_USERNAME"),secret("TITANFORGE_DB_PASSWORD_FILE"))){
    c.setAutoCommit(false);
    try {
     try(var p=c.prepareStatement("select get_lock('titanforge_fresh_demo_seed',10)");var r=p.executeQuery()){if(!r.next()||r.getInt(1)!=1)throw new IllegalStateException("Fresh-demo lock unavailable");}
     String[] tables={"check_in","favorite_gym","gym","login","member","member_subscription","membership","payment","payment_audit","payment_obligation","platform_member","subscription_payment","subscription_plan","tf_auth_session","tf_email_verification","tf_gym_payment_config_audit","tf_gym_payment_method","tf_gym_payment_owner","tf_gym_payment_submission","tf_gym_staff_scope","tf_member_account_link","tf_member_link_request","tf_membership_request","tf_refresh_token","trainer"};
     for(String table:tables)try(var p=c.prepareStatement("select count(*) from "+table);var r=p.executeQuery()){r.next();if(r.getLong(1)!=0)throw new IllegalStateException("Refusing to seed a nonempty installation");}
     var encoder=new BCryptPasswordEncoder();String hash=encoder.encode(password);var today=LocalDate.now();
     int admin=insert(c,"insert into login(Username,Password,Role) values(?,?,'Admin')","portfolio-admin",hash);
     int staff=insert(c,"insert into login(Username,Password,Role) values(?,?,'Staff')","portfolio-staff",hash);
     int north=insert(c,"insert into gym(Name,City,Address,Description) values(?,?,?,?)","Forge North Demo","Demo City","Synthetic demonstration address","A synthetic portfolio gym; not a real venue.");
     int harbor=insert(c,"insert into gym(Name,City,Address,Description) values(?,?,?,?)","Harbor Demo Studio","Demo City","Synthetic demonstration address","A second synthetic gym for isolation demonstrations.");
     insert(c,"insert into membership(Membership_id,Name,Duration_months,Fee,Gym_id) values(6301,'North Standard',3,300.00,?)",north);
     insert(c,"insert into membership(Membership_id,Name,Duration_months,Fee,Gym_id) values(6302,'Harbor Standard',6,500.00,?)",harbor);
     int account=insert(c,"insert into platform_member(full_name,email,password_hash,joined_date) values(?,?,?,?)","Demo Member","member@example.invalid",hash,today);
     int requester=insert(c,"insert into platform_member(full_name,email,password_hash,joined_date) values(?,?,?,?)","Demo Applicant","applicant@example.invalid",hash,today);
     insert(c,"insert into member(Member_id,First_name,Last_name,Email,Membership_id,Join_date,Status,Gym_id) values(6311,'Demo','Member','member@example.invalid',6301,?,'Inactive',?)",today,north);
     insert(c,"insert into member(Member_id,First_name,Last_name,Email,Membership_id,Join_date,Status,Gym_id) values(6312,'Demo','Member','member@example.invalid',6302,?,'Inactive',?)",today,harbor);
     insert(c,"insert into member(Member_id,First_name,Last_name,Email,Membership_id,Join_date,Status,Gym_id) values(6313,'Demo','Applicant','applicant@example.invalid',6301,?,'Inactive',?)",today,north);
     insert(c,"insert into tf_member_account_link(member_id,platform_member_id,gym_id,linked_at,link_method) values(6311,?,?,current_timestamp,'DEMONSTRATION')",account,north);
     insert(c,"insert into tf_member_account_link(member_id,platform_member_id,gym_id,linked_at,link_method) values(6312,?,?,current_timestamp,'DEMONSTRATION')",account,harbor);
     insert(c,"insert into tf_gym_staff_scope(login_id,gym_id,granted_by,granted_at) values(?,?,?,current_timestamp)",staff,north,admin);
     insert(c,"insert into tf_gym_payment_owner(gym_id,login_id,granted_by,granted_at) values(?,?,?,current_timestamp)",north,staff,admin);
     c.commit();System.out.println("Synthetic fresh-demo seed committed. No paid benefits or receipts created. Use the locally generated demo secret; no password is printed.");
    }catch(Exception e){c.rollback();throw new IllegalStateException("Fresh demo refused or failed; transaction rolled back. Check schema and empty-database guard privately.");}
   }
  }catch(Exception e){System.err.println("Demo initialization did not complete. Check fresh target, supported secret files, schema and database access; details suppressed.");System.exit(1);}
 }
}
