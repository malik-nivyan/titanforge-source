package com.titanforge.gym.service;

import com.titanforge.gym.exception.BusinessRuleException;
import com.titanforge.gym.model.PlatformMember;
import com.titanforge.gym.repository.PlatformMemberRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mailbox proof is separate from sign-in and from gym staff's in-person identity check.
 * No delivery service is configured: a platform admin must email the issued code to
 * the exact account address. Neither a gym staff member nor the member can obtain it here. */
@Service
public class MemberEmailVerification {
    public record Status(boolean available,boolean verified,String state,Instant expiresAt){}
    public record Account(int platformMemberId,String name,String email,boolean verified,String state){}
    public record Delivery(int platformMemberId,String email,String code,Instant expiresAt,String deliveryMode){}
    private final JdbcTemplate jdbc;private final PlatformMemberRepository members;private final PasswordEncoder encoder;
    private final Clock clock;private final boolean enabled;private final SecureRandom random=new SecureRandom();
    public MemberEmailVerification(JdbcTemplate jdbc,PlatformMemberRepository members,PasswordEncoder encoder,Clock clock,
            @Value("${app.multigym.enabled:false}")boolean enabled){this.jdbc=jdbc;this.members=members;this.encoder=encoder;this.clock=clock;this.enabled=enabled;}
    public static String canonical(String email){return email==null?"":email.strip().toLowerCase(Locale.ROOT);}
    public static String digest(String email){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical(email).getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException("Email identity could not be prepared.");}}
    private void active(){if(!enabled)throw new BusinessRuleException(503,"Multi-gym identity is not activated.");}
    private PlatformMember owner(){var a=SecurityContextHolder.getContext().getAuthentication();if(a==null)throw new BusinessRuleException(401,"Sign in again.");return members.findByEmail(a.getName()).orElseThrow(()->new BusinessRuleException(401,"Sign in with your member account."));}
    private int administrator(){active();var a=SecurityContextHolder.getContext().getAuthentication();if(a==null||a.getAuthorities().stream().noneMatch(x->"ROLE_ADMIN".equals(x.getAuthority())))throw new BusinessRuleException(403,"Platform administrator access is required.");return jdbc.query("select id from login where Username=? and Role='Admin'",(r,n)->r.getInt(1),a.getName()).stream().findFirst().orElseThrow(()->new BusinessRuleException(403,"Platform administrator access is required."));}
    public boolean verified(PlatformMember member){if(!enabled)return false;return jdbc.queryForObject("select count(*) from tf_email_verification where platform_member_id=? and email_digest=? and state='VERIFIED'",Integer.class,member.getMemberId(),digest(member.getEmail()))==1;}
    public Status status(){if(!enabled)return new Status(false,false,"UNAVAILABLE",null);var m=owner();var rows=jdbc.query("select state,expires_at from tf_email_verification where platform_member_id=? and email_digest=?",(r,n)->new Status(true,"VERIFIED".equals(r.getString(1)),r.getString(1),r.getTimestamp(2).toInstant()),m.getMemberId(),digest(m.getEmail()));if(rows.isEmpty())return new Status(true,false,"UNVERIFIED",null);var s=rows.get(0);return !s.verified()&&!clock.instant().isBefore(s.expiresAt())?new Status(true,false,"EXPIRED",s.expiresAt()):s;}
    public List<Account> accounts(String email){administrator();if(email!=null&&email.length()>254)throw new BusinessRuleException(400,"Enter a valid account email.");List<PlatformMember> selected=email==null||email.isBlank()?members.findAll(org.springframework.data.domain.PageRequest.of(0,200,org.springframework.data.domain.Sort.by("memberId"))).getContent():members.findByEmail(email.strip()).map(List::of).orElse(List.of());return selected.stream().map(m->{boolean verified=verified(m);return new Account(m.getMemberId(),m.getFullName(),m.getEmail(),verified,verified?"VERIFIED":"UNVERIFIED");}).toList();}
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED) public Delivery issue(int accountId){int actor=administrator();var m=members.lockById(accountId).orElseThrow(()->new BusinessRuleException(404,"Platform account not found."));if(verified(m))throw new BusinessRuleException(409,"This account email is already verified.");Instant now=clock.instant(),expires=now.plus(Duration.ofMinutes(15));Integer pending=jdbc.queryForObject("select count(*) from tf_email_verification where platform_member_id=? and email_digest=? and issued_at>?",Integer.class,accountId,digest(m.getEmail()),Timestamp.from(now.minus(Duration.ofMinutes(15))));if(pending>0)throw new BusinessRuleException(429,"A verification code was issued recently. Wait 15 minutes before issuing another.");String alphabet="23456789ABCDEFGHJKLMNPQRSTUVWXYZ";StringBuilder code=new StringBuilder();for(int i=0;i<12;i++)code.append(alphabet.charAt(random.nextInt(alphabet.length())));jdbc.update("delete from tf_email_verification where platform_member_id=?",accountId);jdbc.update("insert into tf_email_verification(platform_member_id,email_digest,challenge_hash,state,issued_by,issued_at,expires_at,attempts) values(?,?,?,?,?,?,?,0)",accountId,digest(m.getEmail()),encoder.encode(code),"PENDING",actor,Timestamp.from(now),Timestamp.from(expires));return new Delivery(accountId,m.getEmail(),code.toString(),expires,"MANUAL_EMAIL_TO_EXACT_ADDRESS");}
    private record Proof(String state,String hash,Instant expiry,int attempts,String digest){}
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED,noRollbackFor=BusinessRuleException.class) public void confirm(String code){
        active();var m=owner();members.lockById(m.getMemberId()).orElseThrow();
        // Typed JDBC reads avoid MySQL DATETIME returning LocalDateTime from a map.
        var rows=jdbc.query("select state,challenge_hash,expires_at,attempts,email_digest from tf_email_verification where platform_member_id=? for update",(rs,n)->new Proof(rs.getString(1),rs.getString(2),rs.getTimestamp(3).toInstant(),rs.getInt(4),rs.getString(5)),m.getMemberId());
        if(rows.isEmpty())throw new BusinessRuleException(409,"Ask support to email a verification code to your account address.");var r=rows.get(0);
        if(!digest(m.getEmail()).equals(r.digest()))throw new BusinessRuleException(409,"The account email changed. Request a new verification.");
        if("VERIFIED".equals(r.state()))return;
        if(!"PENDING".equals(r.state())||r.attempts()>=5||!clock.instant().isBefore(r.expiry()))throw new BusinessRuleException(410,"This email verification expired. Ask support for a new code.");
        if(code==null||code.length()!=12||!encoder.matches(code.toUpperCase(Locale.ROOT),r.hash())){int attempts=r.attempts()+1;jdbc.update("update tf_email_verification set attempts=?,state=? where platform_member_id=?",attempts,attempts>=5?"REJECTED":"PENDING",m.getMemberId());throw new BusinessRuleException(400,"The email verification code is incorrect or expired.");}
        jdbc.update("update tf_email_verification set state='VERIFIED',verified_at=?,challenge_hash=null where platform_member_id=?",Timestamp.from(clock.instant()),m.getMemberId());
    }
}
