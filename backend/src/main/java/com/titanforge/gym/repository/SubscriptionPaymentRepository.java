package com.titanforge.gym.repository;
import com.titanforge.gym.model.SubscriptionPayment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SubscriptionPaymentRepository extends JpaRepository<SubscriptionPayment,Integer> {
 java.util.List<SubscriptionPayment> findByMemberIdOrderByPaymentIdDesc(Integer memberId);
 Optional<SubscriptionPayment> findBySubscriptionId(Integer id);
 boolean existsByReceiptReference(String reference);
}
