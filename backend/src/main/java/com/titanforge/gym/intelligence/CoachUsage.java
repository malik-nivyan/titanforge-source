package com.titanforge.gym.intelligence;

import java.time.*;import java.util.*;import java.security.*;import java.nio.charset.StandardCharsets;import java.util.concurrent.Semaphore;
import org.springframework.stereotype.Component;import com.titanforge.gym.exception.BusinessRuleException;
import static com.titanforge.gym.intelligence.CoachModels.*;

/** Bounded process-local quotas and five-minute retry cache; no request text or account details retained. */
@Component
public class CoachUsage {
    private static class Bucket {long hour;int count;boolean running;long touched;}
    private record Cached(String signature,Reply reply,long expires){}
    public record Ticket(String user,String key,String signature,Reply cached){}
    private final Map<String,Bucket> members=new HashMap<>();private final LinkedHashMap<String,Cached> cache=new LinkedHashMap<>();private final IntelligenceSettings settings;private final Clock clock;private final Semaphore permits;
    public CoachUsage(IntelligenceSettings s,Clock c){settings=s;clock=c;permits=new Semaphore(Math.max(1,Math.min(4,s.getMaxConcurrent())));}
    private String hash(String text){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException();}}
    public synchronized Ticket begin(String principal,String id,String signature){
        try{if(!UUID.fromString(id).toString().equals(id))throw new IllegalArgumentException();}catch(RuntimeException e){throw new BusinessRuleException(400,"A valid Idempotency-Key UUID is required.");}
        long now=clock.instant().getEpochSecond();cache.entrySet().removeIf(e->e.getValue().expires<=now);members.entrySet().removeIf(e->!e.getValue().running&&now-e.getValue().touched>=86400);
        String user=hash(principal),key=user+":"+id,fingerprint=hash(signature);var prior=cache.get(key);if(prior!=null){if(!prior.signature.equals(fingerprint))throw new BusinessRuleException(409,"This request key was used for different training preferences.");return new Ticket(user,key,fingerprint,prior.reply);}
        var bucket=members.get(user);if(bucket==null){if(members.size()>=Math.max(1,Math.min(10000,settings.getMaxMembers())))throw new BusinessRuleException(429,"The coach is busy. Try again later.");bucket=new Bucket();members.put(user,bucket);}bucket.touched=now;
        if(bucket.hour!=now/3600){bucket.hour=now/3600;bucket.count=0;}
        if(bucket.running)throw new BusinessRuleException(429,"Your previous request is still being prepared. Please wait.");
        if(bucket.count>=Math.max(1,Math.min(200,settings.getRequestsPerHour())))throw new BusinessRuleException(429,"Your coach request limit has been reached. Please try again next hour.");
        if(!permits.tryAcquire())throw new BusinessRuleException(429,"The coach is helping other members. Please try again shortly.");
        bucket.running=true;bucket.count++;return new Ticket(user,key,fingerprint,null);
    }
    public synchronized void finish(Ticket ticket,Reply reply){if(ticket.cached!=null)return;var bucket=members.get(ticket.user);if(bucket!=null)bucket.running=false;permits.release();if(reply!=null){cache.put(ticket.key,new Cached(ticket.signature,reply,clock.instant().getEpochSecond()+300));while(cache.size()>300)cache.remove(cache.keySet().iterator().next());}}
    int tracked(){return members.size();}
}
