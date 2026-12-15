package com.titanforge.gym.repository;

import com.titanforge.gym.model.PlatformMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlatformMemberRepository extends JpaRepository<PlatformMember, Integer> {
    Optional<PlatformMember> findByEmail(String email);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select m from PlatformMember m where m.email = :email")
    Optional<PlatformMember> lockByEmail(@org.springframework.data.repository.query.Param("email") String email);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select m from PlatformMember m where m.memberId = :id")
    Optional<PlatformMember> lockById(@org.springframework.data.repository.query.Param("id") Integer id);
    boolean existsByEmail(String email);
}