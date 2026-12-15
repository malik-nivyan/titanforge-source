package com.titanforge.gym.repository;
import com.titanforge.gym.model.PaymentObligation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PaymentObligationRepository extends JpaRepository<PaymentObligation,Integer> {
    Optional<PaymentObligation> findByRequestKey(String key);
    List<PaymentObligation> findByMemberIdOrderByObligationIdDesc(Integer id);
    boolean existsByMemberId(Integer id);
    boolean existsByMembershipId(Integer id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from PaymentObligation o where o.obligationId=:id")
    Optional<PaymentObligation> lockById(@Param("id") Integer id);
}
