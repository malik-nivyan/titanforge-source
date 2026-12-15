package com.titanforge.gym.intelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.titanforge.gym.exception.BusinessRuleException;
import com.titanforge.gym.repository.PlatformMemberRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.time.Clock;
import java.util.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.titanforge.gym.intelligence.CoachModels.*;

/** Optional account-owned structured storage. No chat text or desk-member linkage. */
@Service
@ConditionalOnProperty(name="app.intelligence.persistence-enabled",havingValue="true")
public class CoachStore {
    private final JdbcTemplate jdbc;
    private final PlatformMemberRepository members;
    private final ObjectMapper json;
    private final FitnessLibrary library;
    private final IntelligenceSettings settings;
    private final Clock clock;

    public CoachStore(JdbcTemplate jdbc,PlatformMemberRepository members,ObjectMapper json,FitnessLibrary library,IntelligenceSettings settings,Clock clock){this.jdbc=jdbc;this.members=members;this.json=json;this.library=library;this.settings=settings;this.clock=clock;}
    public record Saved(long id,String name,Profile profile,Plan plan,int variation,Set<String> completedKeys,String createdAt,String updatedAt){}
    public record Summary(long id,String name,String title,String updatedAt){}
    private void enabled(){if(!settings.isEnabled())throw new BusinessRuleException(503,"The fitness coach is unavailable.");}
    private int owner(String principal,boolean lock){enabled();return (lock?members.lockByEmail(principal):members.findByEmail(principal)).orElseThrow(()->new BusinessRuleException(401,"Sign in with a member account.")).getMemberId();}
    private Timestamp now(){return Timestamp.from(clock.instant());}
    private String encode(Object value){try{return json.writeValueAsString(value);}catch(Exception e){throw new IllegalStateException("Fitness data could not be prepared.");}}
    private <T>T decode(String value,Class<T> type){try{return json.readValue(value,type);}catch(Exception e){throw new IllegalStateException("Saved fitness data could not be read.");}}
    private String name(String value){if(value==null||value.isBlank()||value.length()>80||value.codePoints().anyMatch(Character::isISOControl))throw new BusinessRuleException(400,"Use a plan name of 1–80 characters without control characters.");return value.strip();}
    private String key(String value){try{if(!UUID.fromString(value).toString().equals(value))throw new IllegalArgumentException();return value;}catch(RuntimeException e){throw new BusinessRuleException(400,"A valid Idempotency-Key UUID is required.");}}
    private String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException();}}

    public Profile profile(String principal){int member=owner(principal,false);var rows=jdbc.query("select profile_json from tf_fitness_profile where member_id=?",(rs,n)->decode(rs.getString(1),Profile.class).checked(),member);return rows.isEmpty()?null:rows.get(0);}
    @Transactional public Profile saveProfile(String principal,ProfileSave request){if(!request.remember())throw new BusinessRuleException(400,"Choose Remember my fitness preferences before saving.");int member=owner(principal,true);var profile=request.profile().checked();String value=encode(profile);if(jdbc.update("update tf_fitness_profile set profile_json=?,updated_at=? where member_id=?",value,now(),member)==0)jdbc.update("insert into tf_fitness_profile(member_id,profile_json,updated_at) values(?,?,?)",member,value,now());return profile;}
    @Transactional public void deleteProfile(String principal){jdbc.update("delete from tf_fitness_profile where member_id=?",owner(principal,true));}
    public List<Summary> list(String principal){int member=owner(principal,false);return jdbc.query("select plan_id,name,plan_json,updated_at from tf_workout_plan where member_id=? order by plan_id desc limit 50",(rs,n)->new Summary(rs.getLong(1),rs.getString(2),decode(rs.getString(3),Plan.class).title(),rs.getTimestamp(4).toInstant().toString()),member);}
    private Saved row(ResultSet rs,int n)throws SQLException{var keys=decode(rs.getString("completed_keys_json"),String[].class);return new Saved(rs.getLong("plan_id"),rs.getString("name"),decode(rs.getString("profile_json"),Profile.class),decode(rs.getString("plan_json"),Plan.class),rs.getInt("variation"),Set.copyOf(Arrays.asList(keys)),rs.getTimestamp("created_at").toInstant().toString(),rs.getTimestamp("updated_at").toInstant().toString());}
    private Saved get(int member,long id){return jdbc.query("select * from tf_workout_plan where member_id=? and plan_id=?",this::row,member,id).stream().findFirst().orElseThrow(()->new BusinessRuleException(404,"Saved workout not found."));}
    public Saved get(String principal,long id){return get(owner(principal,false),id);}
    @Transactional public Saved save(String principal,PlanSave request,String requestKey){int member=owner(principal,true);String idempotency=key(requestKey),title=name(request.name());var profile=request.profile().checked();if(request.variation()<0||request.variation()>1)throw new BusinessRuleException(400,"Choose a supported workout variation.");String body=hash(title+"|"+profile.canonical()+"|"+request.variation());var prior=jdbc.queryForList("select plan_id,body_hash from tf_workout_plan where member_id=? and request_key=?",member,idempotency);if(!prior.isEmpty()){if(!body.equals(prior.get(0).get("body_hash")))throw new BusinessRuleException(409,"This save key was used for another workout.");return get(member,((Number)prior.get(0).get("plan_id")).longValue());}
        Integer count=jdbc.queryForObject("select count(*) from tf_workout_plan where member_id=?",Integer.class,member);if(count>=settings.planLimit())throw new BusinessRuleException(409,"Your saved-workout limit has been reached. Delete an old plan before saving another.");
        String plan=encode(library.plan(profile,request.variation()));if(plan.length()>32768)throw new BusinessRuleException(400,"This workout is too large to save.");Timestamp time=now();jdbc.update("insert into tf_workout_plan(member_id,name,profile_json,plan_json,variation,completed_keys_json,request_key,body_hash,created_at,updated_at) values(?,?,?,?,?,?,?,?,?,?)",member,title,encode(profile),plan,request.variation(),"[]",idempotency,body,time,time);long id=jdbc.queryForObject("select plan_id from tf_workout_plan where member_id=? and request_key=?",Long.class,member,idempotency);return get(member,id);}
    @Transactional public Saved rename(String principal,long id,Rename request){int member=owner(principal,true);get(member,id);jdbc.update("update tf_workout_plan set name=?,updated_at=? where member_id=? and plan_id=?",name(request.name()),now(),member,id);return get(member,id);}
    @Transactional public void delete(String principal,long id){int member=owner(principal,true);get(member,id);jdbc.update("delete from tf_workout_plan where member_id=? and plan_id=?",member,id);}
    @Transactional public Saved checklist(String principal,long id,Checklist request){int member=owner(principal,true);var saved=get(member,id);Set<String> allowed=new HashSet<>();for(var day:saved.plan().days())for(var exercise:day.exercises())allowed.add(day.label()+":"+exercise.id());if(request.completedKeys()==null||request.completedKeys().size()>120||!allowed.containsAll(request.completedKeys()))throw new BusinessRuleException(400,"Choose exercises from this saved workout.");jdbc.update("update tf_workout_plan set completed_keys_json=?,updated_at=? where member_id=? and plan_id=?",encode(new TreeSet<>(request.completedKeys())),now(),member,id);return get(member,id);}
}
