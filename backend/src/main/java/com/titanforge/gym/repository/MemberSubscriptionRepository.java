package com.titanforge.gym.repository;

import com.titanforge.gym.model.MemberSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberSubscriptionRepository extends JpaRepository<MemberSubscription, Integer> {
    java.util.List<MemberSubscription> findByMemberIdOrderBySubscriptionIdDesc(Integer memberId);
    Optional<MemberSubscription> findFirstByMemberIdAndStatusOrderByStartDateDesc(Integer memberId, String status);
}