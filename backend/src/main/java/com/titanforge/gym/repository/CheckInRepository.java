package com.titanforge.gym.repository;

import com.titanforge.gym.model.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckInRepository extends JpaRepository<CheckIn, Integer> {
    java.util.Optional<CheckIn> findByRequestKey(String key);
    List<CheckIn> findByMemberIdOrderByCheckinTimeDesc(Integer memberId);
    @org.springframework.data.jpa.repository.Query("select count(c) from CheckIn c where c.memberId = :memberId and c.checkinTime >= :start and c.checkinTime < :end")
    long countInMonth(@org.springframework.data.repository.query.Param("memberId") Integer memberId, @org.springframework.data.repository.query.Param("start") LocalDateTime start, @org.springframework.data.repository.query.Param("end") LocalDateTime end);
    long countByMemberIdAndCheckinTimeBetween(Integer memberId, LocalDateTime start, LocalDateTime end);
}