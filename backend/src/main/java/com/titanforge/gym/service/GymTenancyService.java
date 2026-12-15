package com.titanforge.gym.service;

import com.titanforge.gym.exception.BusinessRuleException;
import com.titanforge.gym.repository.GymRepository;
import com.titanforge.gym.repository.MemberRepository;
import com.titanforge.gym.repository.MembershipRepository;
import com.titanforge.gym.repository.PlatformMemberRepository;
import com.titanforge.gym.repository.TrainerRepository;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Additive tenant ownership checks. Old rows stay unassigned until an admin maps them. */
@Service
public class GymTenancyService {
    public record GymOption(int gymId,String name,String city){}
    public record Scope(List<GymOption> gyms,Integer selectedGymId,boolean enabled,boolean platformAdmin){}
    public record StaffOption(int loginId,String username,List<Integer> gymIds){}
    public record MemberOption(int memberId,String label,String email,Integer gymId,Integer membershipId){}
    public record PackageOption(int membershipId,String name,Integer gymId){}
    public record TrainerOption(int trainerId,String label,Integer gymId){}
    public record AdminOptions(List<GymOption> gyms,List<StaffOption> staff,List<MemberOption> members,List<PackageOption> packages,List<TrainerOption> trainers){}
    public record LinkStarted(long requestId,String handoffCode,Instant expiresAt,String deliveryMethod){}
    public record LinkRequest(long requestId,String gymName,String city,Instant expiresAt,String status){}
    public record LinkState(boolean linked,String status,Instant expiresAt){}
    public record Association(int gymId,String gymName,String city,String address,String coverImageUrl,int memberId,
        String status,String packageName,Integer durationMonths,LocalDate joinedAt,LocalDate expiresAt){}
    private record StaffScope(int loginId,Set<Integer> gyms){}
    @org.springframework.beans.factory.annotation.Autowired private MemberEmailVerification emailVerification;
    private final JdbcTemplate jdbc;private final PlatformMemberRepository platformMembers;private final MemberRepository members;
    private final MembershipRepository packages;private final TrainerRepository trainers;private final GymRepository gyms;
    private final PasswordEncoder encoder;private final boolean enabled;private final SecureRandom random=new SecureRandom();private final Clock clock;
    public GymTenancyService(JdbcTemplate jdbc,PlatformMemberRepository platformMembers,MemberRepository members,
        MembershipRepository packages,TrainerRepository trainers,GymRepository gyms,PasswordEncoder encoder,Clock clock,
        @Value("${app.multigym.enabled:false}") boolean enabled){
        this.jdbc=jdbc;this.platformMembers=platformMembers;this.members=members;this.packages=packages;this.trainers=trainers;this.gyms=gyms;this.encoder=encoder;this.clock=clock;this.enabled=enabled;
    }
    public boolean enabled(){return enabled;}
    private Authentication auth(){var a=SecurityContextHolder.getContext().getAuthentication();if(a==null||!a.isAuthenticated()||a.getName()==null)throw new BusinessRuleException(401,"Sign in again to continue.");return a;}
    public boolean platformAdmin(){boolean authority=auth().getAuthorities().stream().anyMatch(a->"ROLE_ADMIN".equals(a.getAuthority()));if(!enabled||!authority)return authority;return jdbc.queryForObject("select count(*) from login where Username=? and Role='Admin'",Integer.class,auth().getName())==1;}
    public boolean staff(){return auth().getAuthorities().stream().anyMatch(a->"ROLE_STAFF".equals(a.getAuthority()));}
    public boolean tenantStaff(){if(!enabled)return false;if(platformAdmin())return false;if(!staff())throw new BusinessRuleException(403,"Your current account role does not authorize gym records.");return true;}
    private String principal(){return auth().getName();}
    private int staffId(){return jdbc.query("select id from login where Username=? and Role='Staff'",(r,n)->r.getInt(1),principal()).stream().findFirst().orElseThrow(()->new BusinessRuleException(403,"This staff account is unavailable."));}
    private Set<Integer> allowedGyms(){int id=staffId();return new HashSet<>(jdbc.query("select gym_id from tf_gym_staff_scope where login_id=?",(r,n)->r.getInt(1),id));}
    private Integer selectedHeader(){try{var attr=org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();if(!(attr instanceof org.springframework.web.context.request.ServletRequestAttributes a))return null;String raw=a.getRequest().getHeader("X-TitanForge-Gym-Id");return raw==null||raw.isBlank()?null:Integer.valueOf(raw);}catch(NumberFormatException e){throw new BusinessRuleException(400,"Choose a valid gym workspace.");}}
    public Integer currentGymId(){if(!enabled||platformAdmin())return null;if(!staff())throw new BusinessRuleException(403,"This operation requires an authorized gym workspace.");Set<Integer> grants=allowedGyms();if(grants.isEmpty())throw new BusinessRuleException(403,"Your staff account has no gym access assignment. Ask a platform administrator.");Integer requested=selectedHeader();if(requested!=null){if(!grants.contains(requested))throw new BusinessRuleException(403,"You do not have access to that gym.");return requested;}if(grants.size()==1)return grants.iterator().next();throw new BusinessRuleException(409,"Select an authorized gym workspace and retry.");}
    public Set<Integer> scopedMemberIds(){if(!enabled||platformAdmin())return null;Integer gym=currentGymId();return new HashSet<>(jdbc.query("select Member_id from member where Gym_id=?",(r,n)->r.getInt(1),gym));}
    public Set<Integer> scopedPackageIds(){if(!enabled||platformAdmin())return null;Integer gym=currentGymId();return new HashSet<>(jdbc.query("select Membership_id from membership where Gym_id=?",(r,n)->r.getInt(1),gym));}
    public Set<Integer> scopedTrainerIds(){if(!enabled||platformAdmin())return null;Integer gym=currentGymId();return new HashSet<>(jdbc.query("select Trainer_id from trainer where Gym_id=?",(r,n)->r.getInt(1),gym));}
    public Integer creationGym(Integer requested){if(!enabled)return requested;if(platformAdmin()){if(requested==null)return null;if(!gyms.existsById(requested))throw new BusinessRuleException(400,"Choose an existing gym.");return requested;}Integer selected=currentGymId();if(requested!=null&&!requested.equals(selected))throw new BusinessRuleException(403,"A staff member cannot assign records to another gym.");return selected;}
    public String memberFilter(String alias){return tenantStaff()?" and "+alias+".Gym_id=:tenantGymId":"";}
    public void addTenantParameter(org.springframework.jdbc.core.namedparam.MapSqlParameterSource params){if(tenantStaff())params.addValue("tenantGymId",currentGymId());}
    public String tenantMemberSql(String alias){return tenantStaff()?" and "+alias+".member_id in (select Member_id from member where Gym_id=:tenantGymId)":"";}
    public String tenantBusinessMemberSql(String alias){return tenantStaff()?" and "+alias+".Member_id in (select Member_id from member where Gym_id=:tenantGymId)":"";}
    public boolean isPlatformAccountForGym(String email,int gymId){if(!enabled)return true;Integer account=platformMembers.findByEmail(email).map(p->p.getMemberId()).orElse(null);if(account==null)return false;return jdbc.queryForObject("select count(*) from tf_member_account_link where platform_member_id=? and gym_id=?",Integer.class,account,gymId)>0;}
    public void requireActiveGymMembership(String email,int gymId){
        if(!enabled)return;
        var owner=platformMembers.findByEmail(email).orElseThrow(()->new BusinessRuleException(401,"Sign in again."));
        var rows=jdbc.query("select m.Status,m.Join_date,p.Duration_months from tf_member_account_link l join member m on m.Member_id=l.member_id and m.Gym_id=l.gym_id left join membership p on p.Membership_id=m.Membership_id and p.Gym_id=l.gym_id where l.platform_member_id=? and l.gym_id=?",(r,n)->new Object[]{r.getString(1),r.getObject(2,LocalDate.class),(Integer)r.getObject(3)},owner.getMemberId(),gymId);
        if(rows.isEmpty())throw new BusinessRuleException(403,"A linked gym membership is required for this check-in.");
        var r=rows.get(0);LocalDate start=(LocalDate)r[1];Integer months=(Integer)r[2];LocalDate today=LocalDate.now(clock);
        if(!"Active".equals(r[0])||start==null||months==null||months<1||start.isAfter(today)||!today.isBefore(start.plusMonths(months)))throw new BusinessRuleException(403,"This gym membership is not currently active.");
    }
    public List<GymOption> visibleGyms(){if(!enabled||platformAdmin())return allGyms();Set<Integer> ids=allowedGyms();if(ids.isEmpty())return List.of();return allGyms().stream().filter(g->ids.contains(g.gymId())).toList();}
    public Scope scope(){if(!enabled)return new Scope(List.of(),null,false,platformAdmin());if(platformAdmin())return new Scope(allGyms(),null,true,true);Set<Integer> ids=allowedGyms();Integer requested=selectedHeader();Integer selected=requested!=null&&ids.contains(requested)?requested:ids.size()==1?ids.iterator().next():null;return new Scope(allGyms().stream().filter(g->ids.contains(g.gymId())).toList(),selected,true,false);}
    private List<GymOption> allGyms(){return jdbc.query("select Gym_id,Name,City from gym order by Name,Gym_id",(r,n)->new GymOption(r.getInt(1),r.getString(2),r.getString(3)));}
    public void requireGym(Integer gymId){if(!enabled||platformAdmin())return;if(gymId==null||!Objects.equals(currentGymId(),gymId))throw new BusinessRuleException(404,"Record not found.");}
    public void requireMember(Integer memberId){if(!enabled||platformAdmin())return;if(memberId==null||jdbc.queryForObject("select count(*) from member where Member_id=? and Gym_id=?",Integer.class,memberId,currentGymId())==0)throw new BusinessRuleException(404,"Record not found.");}
    public void requirePackage(Integer packageId){if(!enabled||platformAdmin())return;if(packageId==null||jdbc.queryForObject("select count(*) from membership where Membership_id=? and Gym_id=?",Integer.class,packageId,currentGymId())==0)throw new BusinessRuleException(404,"Record not found.");}
    public void requireTrainer(Integer trainerId){if(!enabled||platformAdmin())return;if(trainerId==null||jdbc.queryForObject("select count(*) from trainer where Trainer_id=? and Gym_id=?",Integer.class,trainerId,currentGymId())==0)throw new BusinessRuleException(404,"Record not found.");}
    public Integer createGymMemberScope(){return enabled&&!platformAdmin()?currentGymId():null;}
    public void assertPackageAndTrainer(Integer membershipId,Integer trainerId){if(!enabled||platformAdmin())return;if(membershipId!=null)requirePackage(membershipId);if(trainerId!=null)requireTrainer(trainerId);}
    public void assertRecordConsistency(Integer gymId,Integer membershipId,Integer trainerId){
        if(!enabled||gymId==null)return;
        if(membershipId!=null){var rows=jdbc.queryForList("select Gym_id from membership where Membership_id=?",Integer.class,membershipId);if(rows.isEmpty())throw new BusinessRuleException(400,"Choose an existing package.");if(rows.get(0)!=null&&!Objects.equals(rows.get(0),gymId))throw new BusinessRuleException(409,"The package must belong to the member's gym.");}
        if(trainerId!=null){var rows=jdbc.queryForList("select Gym_id from trainer where Trainer_id=?",Integer.class,trainerId);if(rows.isEmpty())throw new BusinessRuleException(400,"Choose an existing trainer.");if(rows.get(0)!=null&&!Objects.equals(rows.get(0),gymId))throw new BusinessRuleException(409,"The trainer must belong to the member's gym.");}
    }
    public void protectLinkedEmail(int memberId,String email){if(!enabled)return;Integer linked=jdbc.queryForObject("select count(*) from tf_member_account_link where member_id=?",Integer.class,memberId);if(linked>0){String original=jdbc.queryForObject("select Email from member where Member_id=?",String.class,memberId);if(!MemberEmailVerification.canonical(original).equals(MemberEmailVerification.canonical(email)))throw new BusinessRuleException(409,"A linked member email requires platform administrator identity review before correction.");}}
    public LinkState linkState(int memberId){if(!enabled)throw new BusinessRuleException(503,"Gym account linking is not activated.");requireMember(memberId);boolean linked=jdbc.queryForObject("select count(*) from tf_member_account_link where member_id=?",Integer.class,memberId)>0;if(linked)return new LinkState(true,"LINKED",null);var rows=jdbc.query("select status,expires_at from tf_member_link_request where member_id=? order by request_id desc limit 1",(r,n)->new LinkState(false,r.getString(1),r.getTimestamp(2).toInstant()),memberId);if(rows.isEmpty())return new LinkState(false,"NOT_REQUESTED",null);var state=rows.get(0);return "PENDING".equals(state.status())&&!clock.instant().isBefore(state.expiresAt())?new LinkState(false,"EXPIRED",state.expiresAt()):state;
    }

    public AdminOptions adminOptions(){requireAdmin();return new AdminOptions(allGyms(),jdbc.query("select l.id,l.Username,group_concat(s.gym_id order by s.gym_id) from login l left join tf_gym_staff_scope s on s.login_id=l.id where l.Role='Staff' group by l.id,l.Username order by l.Username",(r,n)->new StaffOption(r.getInt(1),r.getString(2),r.getString(3)==null?List.of():Arrays.stream(r.getString(3).split(",")).map(Integer::valueOf).toList())),
        jdbc.query("select Member_id,concat(First_name,' ',Last_name),Email,Gym_id,Membership_id from member order by Member_id",(r,n)->new MemberOption(r.getInt(1),r.getString(2),r.getString(3),(Integer)r.getObject(4),(Integer)r.getObject(5))),
        jdbc.query("select Membership_id,Name,Gym_id from membership order by Membership_id",(r,n)->new PackageOption(r.getInt(1),r.getString(2),(Integer)r.getObject(3))),
        jdbc.query("select Trainer_id,concat(First_name,' ',Last_name),Gym_id from trainer order by Trainer_id",(r,n)->new TrainerOption(r.getInt(1),r.getString(2),(Integer)r.getObject(3))));}
    private void requireAdmin(){if(!platformAdmin())throw new BusinessRuleException(403,"Platform administrator access is required.");}
    @Transactional public void setStaffScopes(int loginId,List<Integer> gymIds){requireAdmin();if(gymIds==null||gymIds.size()>50||new HashSet<>(gymIds).size()!=gymIds.size())throw new BusinessRuleException(400,"Choose a valid, unique gym list.");Integer target=jdbc.query("select id from login where id=? and Role='Staff'",(r,n)->r.getInt(1),loginId).stream().findFirst().orElseThrow(()->new BusinessRuleException(404,"Staff account not found."));int actor=staffIdForAdmin();for(Integer gymId:gymIds)if(gymId==null||!gyms.existsById(gymId))throw new BusinessRuleException(400,"Choose an existing gym.");jdbc.update("delete from tf_gym_staff_scope where login_id=?",target);for(Integer gymId:gymIds)jdbc.update("insert into tf_gym_staff_scope(login_id,gym_id,granted_by,granted_at) values(?,?,?,?)",target,gymId,actor,Timestamp.from(clock.instant()));}
    private int staffIdForAdmin(){return jdbc.query("select id from login where Username=?",(r,n)->r.getInt(1),principal()).stream().findFirst().orElseThrow(()->new BusinessRuleException(403,"Administrator account was not found."));}
    @Transactional public void assignRecord(String kind,int id,int gymId){requireAdmin();if(!gyms.existsById(gymId))throw new BusinessRuleException(400,"Choose an existing gym.");switch(kind){case "member"->{if(!members.existsById(id))throw new BusinessRuleException(404,"Member record not found.");var current=jdbc.queryForList("select Gym_id from member where Member_id=? for update",Integer.class,id).get(0);if(current!=null&&!current.equals(gymId))throw new BusinessRuleException(409,"This member already belongs to another gym. Review its history before changing ownership.");var refs=jdbc.query("select Membership_id,Trainer_id from member where Member_id=?",(r,n)->new Integer[]{(Integer)r.getObject(1),(Integer)r.getObject(2)},id).get(0);assertRecordConsistency(gymId,refs[0],refs[1]);jdbc.update("update member set Gym_id=? where Member_id=?",gymId,id);}case "membership"->{if(!packages.existsById(id))throw new BusinessRuleException(404,"Membership package not found.");var current=jdbc.queryForList("select Gym_id from membership where Membership_id=? for update",Integer.class,id).get(0);if(current!=null&&!current.equals(gymId))throw new BusinessRuleException(409,"This package already belongs to another gym.");if(jdbc.queryForObject("select count(*) from member where Membership_id=? and Gym_id is not null and Gym_id<>?",Integer.class,id,gymId)>0)throw new BusinessRuleException(409,"Existing members using this package are assigned to another gym.");jdbc.update("update membership set Gym_id=? where Membership_id=?",gymId,id);}case "trainer"->{if(!trainers.existsById(id))throw new BusinessRuleException(404,"Trainer record not found.");var current=trainers.findById(id).orElseThrow().getGymId();if(current!=null&&!current.equals(gymId))throw new BusinessRuleException(409,"This trainer already belongs to another gym.");if(jdbc.queryForObject("select count(*) from member where Trainer_id=? and Gym_id is not null and Gym_id<>?",Integer.class,id,gymId)>0)throw new BusinessRuleException(409,"Existing members assigned to this trainer belong to another gym.");jdbc.update("update trainer set Gym_id=? where Trainer_id=?",gymId,id);}default->throw new BusinessRuleException(400,"Unknown record type.");}}
    private String emailDigest(String email){return MemberEmailVerification.digest(email);}
    private String randomCode(){String alphabet="23456789ABCDEFGHJKLMNPQRSTUVWXYZ";StringBuilder b=new StringBuilder(8);for(int i=0;i<8;i++)b.append(alphabet.charAt(random.nextInt(alphabet.length())));return b.toString();}
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED) public LinkStarted startLink(int memberId){
        if(!enabled)throw new BusinessRuleException(503,"Multi-gym linking is not activated.");
        if(!staff())throw new BusinessRuleException(403,"Only assigned gym staff can initiate a link.");
        requireMember(memberId);var record=members.lockById(memberId).orElseThrow(()->new BusinessRuleException(404,"Member record not found."));
        if(record.getGymId()==null||record.getEmail()==null||record.getEmail().isBlank())throw new BusinessRuleException(409,"Assign this record to a gym and verify its email with the customer first.");
        var target=platformMembers.findByEmail(record.getEmail().strip()).orElse(null);
        if(target==null||!emailVerification.verified(target))throw new BusinessRuleException(409,"No verified platform account matches this gym email. Ask the customer to sign in or register themselves and complete email verification with platform support. No duplicate account was created.");
        if(jdbc.queryForObject("select count(*) from tf_member_account_link where member_id=?",Integer.class,memberId)>0)throw new BusinessRuleException(409,"This member record is already linked.");
        Instant now=clock.instant();int staffId=staffId();
        if(jdbc.queryForObject("select count(*) from tf_member_link_request where requested_by=? and requested_at>?",Integer.class,staffId,Timestamp.from(now.minus(Duration.ofHours(1))))>=24)throw new BusinessRuleException(429,"Too many linking requests. Try again later.");
        jdbc.update("update tf_member_link_request set status='EXPIRED',decided_at=? where member_id=? and status='PENDING' and expires_at<=?",Timestamp.from(now),memberId,Timestamp.from(now));
        if(jdbc.queryForObject("select count(*) from tf_member_link_request where member_id=? and status='PENDING'",Integer.class,memberId)>0)throw new BusinessRuleException(409,"Member approval is already pending. Check the link status.");
        String code=randomCode();Instant expires=now.plus(Duration.ofMinutes(15));KeyHolder key=new GeneratedKeyHolder();
        jdbc.update((PreparedStatementCreator)con->{var ps=con.prepareStatement("insert into tf_member_link_request(member_id,gym_id,email_digest,challenge_hash,status,requested_by,requested_at,expires_at,attempts) values(?,?,?,?,?,?,?,?,0)",java.sql.Statement.RETURN_GENERATED_KEYS);ps.setInt(1,memberId);ps.setInt(2,record.getGymId());ps.setString(3,emailDigest(target.getEmail()));ps.setString(4,encoder.encode(code));ps.setString(5,"PENDING");ps.setInt(6,staffId);ps.setTimestamp(7,Timestamp.from(now));ps.setTimestamp(8,Timestamp.from(expires));return ps;},key);
        return new LinkStarted(Objects.requireNonNull(key.getKey()).longValue(),code,expires,"IN_PERSON");
    }
    private record MemberRow(String email,int gymId){}
    public List<LinkRequest> myRequests(){if(!enabled)return List.of();var member=platformMembers.findByEmail(principal()).orElseThrow(()->new BusinessRuleException(401,"Sign in again."));if(!emailVerification.verified(member))return List.of();return jdbc.query("select r.request_id,g.Name,g.City,r.expires_at,r.status from tf_member_link_request r join gym g on g.Gym_id=r.gym_id where r.email_digest=? order by r.request_id desc limit 30",(r,n)->{String status=r.getString(5);Instant expiry=r.getTimestamp(4).toInstant();return new LinkRequest(r.getLong(1),r.getString(2),r.getString(3),expiry,"PENDING".equals(status)&&!clock.instant().isBefore(expiry)?"EXPIRED":status);},emailDigest(member.getEmail()));}
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED,noRollbackFor=BusinessRuleException.class) public void decide(long id,String code,boolean accept){
        if(!enabled)throw new BusinessRuleException(503,"Multi-gym linking is not activated.");
        var member=platformMembers.findByEmail(principal()).orElseThrow(()->new BusinessRuleException(401,"Sign in again."));
        
        // Consistent lock order: local member -> platform account -> request. Serializes
        // duplicate account/gym approvals without an email-only merge or deadlock cycle.
        var identity=jdbc.queryForList("select member_id,email_digest from tf_member_link_request where request_id=?",id);
        if(identity.isEmpty()||!emailDigest(member.getEmail()).equals(identity.get(0).get("email_digest")))throw new BusinessRuleException(404,"Link request not found.");
        if(!emailVerification.verified(member))throw new BusinessRuleException(409,"Verify your account email before approving a gym link.");
        int memberId=((Number)identity.get(0).get("member_id")).intValue();
        var local=members.lockById(memberId).orElseThrow(()->new BusinessRuleException(404,"Member record not found."));
        platformMembers.lockById(member.getMemberId()).orElseThrow();
        var r=jdbc.query("select request_id,member_id,gym_id,email_digest,challenge_hash,status,expires_at,attempts from tf_member_link_request where request_id=? for update",(rs,n)->new RequestRow(rs.getLong(1),rs.getInt(2),rs.getInt(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getTimestamp(7).toInstant(),rs.getInt(8)),id).get(0);
        if(!"PENDING".equals(r.status))throw new BusinessRuleException(409,"This request has already been decided.");
        if(!clock.instant().isBefore(r.expiry)||r.attempts>=5){jdbc.update("update tf_member_link_request set status='EXPIRED',decided_at=? where request_id=?",Timestamp.from(clock.instant()),id);throw new BusinessRuleException(410,"This link request expired. Ask gym staff for a new request.");}
        if(!Objects.equals(local.getGymId(),r.gymId)||!emailDigest(local.getEmail()).equals(r.digest)){jdbc.update("update tf_member_link_request set status='REJECTED',decided_at=? where request_id=?",Timestamp.from(clock.instant()),id);throw new BusinessRuleException(409,"The gym record changed. Staff must verify it and start a new request.");}
        if(!accept){jdbc.update("update tf_member_link_request set status='REJECTED',decided_at=? where request_id=?",Timestamp.from(clock.instant()),id);return;}
        if(code==null||!encoder.matches(code.toUpperCase(Locale.ROOT),r.codeHash)){int attempts=r.attempts+1;jdbc.update("update tf_member_link_request set attempts=?,status=?,decided_at=? where request_id=?",attempts,attempts>=5?"REJECTED":"PENDING",attempts>=5?Timestamp.from(clock.instant()):null,id);throw new BusinessRuleException(400,"The in-person code is incorrect or expired.");}
        if(jdbc.queryForObject("select count(*) from tf_member_account_link where member_id=? or (gym_id=? and platform_member_id=?)",Integer.class,memberId,r.gymId,member.getMemberId())>0)throw new BusinessRuleException(409,"A link already exists for this record or for your account at this gym.");
        jdbc.update("insert into tf_member_account_link(member_id,platform_member_id,gym_id,linked_at,link_method) values(?,?,?,?,?)",memberId,member.getMemberId(),r.gymId,Timestamp.from(clock.instant()),"EMAIL_AND_IN_PERSON");
        jdbc.update("update tf_member_link_request set status='ACCEPTED',decided_at=? where request_id=?",Timestamp.from(clock.instant()),id);
    }
    private record RequestRow(long id,int memberId,int gymId,String digest,String codeHash,String status,Instant expiry,int attempts){}
    public List<Association> associations(){if(!enabled)return List.of();var member=platformMembers.findByEmail(principal()).orElseThrow(()->new BusinessRuleException(401,"Sign in again to continue."));return jdbc.query("select g.Gym_id,g.Name,g.City,g.Address,g.Cover_image_url,m.Member_id,m.Status,p.Name,p.Duration_months,m.Join_date from tf_member_account_link l join member m on m.Member_id=l.member_id and m.Gym_id=l.gym_id join gym g on g.Gym_id=l.gym_id left join membership p on p.Membership_id=m.Membership_id and p.Gym_id=l.gym_id where l.platform_member_id=? order by g.Name",(r,n)->{LocalDate start=r.getObject(10,LocalDate.class);Integer months=(Integer)r.getObject(9);LocalDate expiry=start==null||months==null?null:start.plusMonths(months);return new Association(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getInt(6),start!=null&&start.isAfter(LocalDate.now(clock))?"Inactive":effective(r.getString(7),expiry),r.getString(8),months,start,expiry);},member.getMemberId());}
    public record GymPayment(int paymentId,Integer obligationId,String amount,LocalDate paymentDate,String paymentMethod,String status,String reference,String packageName){}
    public List<GymPayment> myPayments(int gymId){if(!enabled)return List.of();var m=platformMembers.findByEmail(principal()).orElseThrow(()->new BusinessRuleException(401,"Sign in again."));Integer local=jdbc.queryForList("select member_id from tf_member_account_link where platform_member_id=? and gym_id=?",Integer.class,m.getMemberId(),gymId).stream().findFirst().orElseThrow(()->new BusinessRuleException(404,"Gym association not found."));return jdbc.query("select p.Payment_id,p.obligation_id,p.Amount,p.Payment_date,p.Payment_method,p.Status,p.reference,o.package_name from payment p left join payment_obligation o on o.obligation_id=p.obligation_id and o.member_id=p.Member_id where p.Member_id=? and coalesce(p.Deleted,false)=false order by p.Payment_id desc limit 100",(r,n)->new GymPayment(r.getInt(1),(Integer)r.getObject(2),r.getBigDecimal(3)==null?null:r.getBigDecimal(3).toPlainString(),r.getObject(4,LocalDate.class),r.getString(5),r.getString(6),r.getString(7),r.getString(8)),local);}
    private String effective(String status,LocalDate expiry){if(!"Active".equals(status))return status;if(expiry==null||!clock.instant().atZone(ZoneOffset.UTC).toLocalDate().isBefore(expiry))return "Expired";return "Active";}
}
