package com.titanforge.gym.repository;

import com.titanforge.gym.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    java.util.Optional<Payment> findByRequestKey(String key);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Payment p where p.paymentId = :id")
    java.util.Optional<Payment> lockById(@org.springframework.data.repository.query.Param("id") Integer id);
    List<Payment> findByObligationIdOrderByPaymentIdAsc(Integer id);
    List<Payment> findByMemberId(Integer memberId);

    List<Payment> findByStatus(String status);
    org.springframework.data.domain.Page<Payment> findByObligationId(Integer id,org.springframework.data.domain.Pageable page);
}
