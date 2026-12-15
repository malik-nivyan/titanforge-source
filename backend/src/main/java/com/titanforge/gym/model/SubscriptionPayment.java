package com.titanforge.gym.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="subscription_payment") @Getter @Setter @NoArgsConstructor
public class SubscriptionPayment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer paymentId;
 @Column(nullable=false, unique=true) private Integer subscriptionId;
 @Column(nullable=false) private Integer memberId;
 @Column(nullable=false, precision=19, scale=2) private BigDecimal amount;
 @Column(nullable=false, length=20) private String status;
 @Column(unique=true, length=100) private String receiptReference;
 @Column(length=80) private String paymentMethod;
 private LocalDate paymentDate;
 @Column(length=255) private String confirmedBy;
}
