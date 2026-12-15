package com.titanforge.gym.controller;
import com.titanforge.gym.dto.*;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.service.SubscriptionService;
import com.titanforge.gym.exception.BusinessRuleException;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.*;
import java.util.*;
@RestController @RequestMapping("/api/checkins")
public class CheckInController {
 private final CheckInRepository visits; private final GymRepository gyms; private final PlatformMemberRepository members;
 private final MemberSubscriptionRepository subscriptions; private final SubscriptionPlanRepository plans;
 private final SubscriptionService service;private final Clock clock;
 @org.springframework.beans.factory.annotation.Autowired private com.titanforge.gym.service.GymTenancyService tenancy;
 public CheckInController(CheckInRepository v,GymRepository g,PlatformMemberRepository m,MemberSubscriptionRepository s,SubscriptionPlanRepository p,SubscriptionService service,Clock clock){visits=v;gyms=g;members=m;subscriptions=s;plans=p;this.service=service;this.clock=clock;}
 @Transactional @PostMapping public CheckInResult checkIn(@Valid @RequestBody CheckInRequest request,Principal principal,@RequestHeader(value="Idempotency-Key",required=false) String key){
  PlatformMember member=members.lockByEmail(principal.getName()).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));
  if(key!=null)try{if(!UUID.fromString(key).toString().equals(key))throw new IllegalArgumentException();}catch(IllegalArgumentException ex){throw new BusinessRuleException(400,"Invalid request key.");}
  Gym gym=gyms.findById(request.getGymId()).orElseThrow(()->new BusinessRuleException(400,"That gym does not exist."));tenancy.requireActiveGymMembership(principal.getName(),gym.getGymId());
  if(key!=null){CheckIn prior=visits.findByRequestKey(key).orElse(null);if(prior!=null){if(!member.getMemberId().equals(prior.getMemberId())||!gym.getGymId().equals(prior.getGymId()))throw new BusinessRuleException(409,"Request key already used.");Integer priorLimit=tenancy.enabled()?subscriptions.findByMemberIdOrderBySubscriptionIdDesc(member.getMemberId()).stream().filter(service::eligible).findFirst().flatMap(s->plans.findById(s.getPlanId())).map(SubscriptionPlan::getCheckinsPerMonth).orElse(null):subscriptions.findByMemberIdOrderBySubscriptionIdDesc(member.getMemberId()).stream().filter(service::eligible).findFirst().flatMap(s->plans.findById(s.getPlanId())).map(SubscriptionPlan::getCheckinsPerMonth).orElse(null);return result(prior,gym,priorLimit);}}
  MemberSubscription sub=subscriptions.findByMemberIdOrderBySubscriptionIdDesc(member.getMemberId()).stream().filter(service::eligible).findFirst().orElse(null);
  if(!tenancy.enabled()&&sub==null)throw new BusinessRuleException(403,"You need an active membership to check in." );
  SubscriptionPlan plan=sub==null?null:plans.findById(sub.getPlanId()).orElse(null);
  if(sub!=null&&plan==null)throw new BusinessRuleException(403,"Your membership plan is unavailable. Please contact the gym.");
  LocalDateTime start=LocalDate.now(clock).withDayOfMonth(1).atStartOfDay();long used=visits.countInMonth(member.getMemberId(),start,start.plusMonths(1));
  if(plan!=null&&plan.getCheckinsPerMonth()!=null&&used>=plan.getCheckinsPerMonth())throw new BusinessRuleException(400,"You have used all check-ins for this month.");
  CheckIn visit=CheckIn.builder().memberId(member.getMemberId()).gymId(gym.getGymId()).checkinTime(LocalDateTime.now(clock)).requestKey(key).build();visits.saveAndFlush(visit);
  return new CheckInResult(gym.getName(),visit.getCheckinTime(),(int)(used+1),plan==null?null:plan.getCheckinsPerMonth());
 }
 private CheckInResult result(CheckIn v,Gym gym,Integer limit){LocalDateTime start=v.getCheckinTime().toLocalDate().withDayOfMonth(1).atStartOfDay();return new CheckInResult(gym.getName(),v.getCheckinTime(),(int)visits.countInMonth(v.getMemberId(),start,start.plusMonths(1)),limit);}
 @GetMapping("/me") public List<CheckInHistoryItem> history(Principal p){PlatformMember member=members.findByEmail(p.getName()).orElseThrow(()->new BusinessRuleException(401,"Please sign in again."));return visits.findByMemberIdOrderByCheckinTimeDesc(member.getMemberId()).stream().map(v->{Gym g=gyms.findById(v.getGymId()).orElse(null);return new CheckInHistoryItem(v.getCheckinId(),g==null?"Unknown gym":g.getName(),g==null?"":g.getCity(),v.getCheckinTime());}).toList();}
}
