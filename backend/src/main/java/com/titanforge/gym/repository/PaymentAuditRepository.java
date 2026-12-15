package com.titanforge.gym.repository;
import com.titanforge.gym.model.PaymentAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PaymentAuditRepository extends JpaRepository<PaymentAudit,Long> {
    List<PaymentAudit> findByObligationIdOrderByAuditIdAsc(Integer id);
    org.springframework.data.domain.Page<PaymentAudit> findByObligationId(Integer id,org.springframework.data.domain.Pageable page);
}
