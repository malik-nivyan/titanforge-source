package com.titanforge.gym.repository;

import com.titanforge.gym.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Integer> {

    List<Member> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String first, String last);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.memberId = :id")
    java.util.Optional<Member> lockById(@Param("id") Integer id);
    boolean existsByMembershipId(Integer membershipId);
    long countByStatus(String status);

    @Query("SELECT m FROM Member m WHERE m.status = 'Active'")
    List<Member> findAllActive();
}
