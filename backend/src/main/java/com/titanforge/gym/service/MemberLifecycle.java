package com.titanforge.gym.service;
import com.titanforge.gym.model.*;
import com.titanforge.gym.repository.*;
import com.titanforge.gym.exception.BusinessRuleException;
import java.time.*;
import org.springframework.stereotype.Service;
@Service
public class MemberLifecycle {
 private final MembershipRepository plans;private final TrainerRepository trainers;private final Clock clock;
 public MemberLifecycle(MembershipRepository p,TrainerRepository t,Clock c){plans=p;trainers=t;clock=c;}
 public Member view(Member member){Membership plan=member.getMembershipId()==null?null:plans.findById(member.getMembershipId()).orElse(null);LocalDate end=plan==null||plan.getDurationMonths()==null||member.getJoinDate()==null?null:member.getJoinDate().plusMonths(plan.getDurationMonths());member.setExpiresOn(end);member.setEffectiveStatus("Active".equals(member.getStatus())&&(end==null||!LocalDate.now(clock).isBefore(end)||member.getJoinDate().isAfter(LocalDate.now(clock)))?"Inactive":member.getStatus());return member;}
 public void validate(Member m){if(m.getTrainerId()!=null&&!trainers.existsById(m.getTrainerId()))throw new BusinessRuleException(400,"Choose an existing trainer.");if(m.getMembershipId()!=null&&!plans.existsById(m.getMembershipId()))throw new BusinessRuleException(400,"Choose an existing membership.");if(!java.util.Set.of("Active","Inactive").contains(m.getStatus()==null?"":m.getStatus()))throw new BusinessRuleException(400,"Choose Active or Inactive status.");if("Active".equals(m.getStatus())){view(m);if(!"Active".equals(m.getEffectiveStatus()))throw new BusinessRuleException(400,"An active membership requires a valid plan and current membership dates.");}}
}
