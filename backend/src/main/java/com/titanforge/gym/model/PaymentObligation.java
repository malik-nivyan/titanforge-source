package com.titanforge.gym.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Agreed gym package quote. Receipts remain in payment; balances are never stored twice. */
@Entity @Table(name="payment_obligation") @Getter @Setter @NoArgsConstructor
public class PaymentObligation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer obligationId;
    @Column(nullable=false) private Integer memberId;
    @Column(nullable=false) private Integer membershipId;
    @Column(nullable=false,length=255) private String memberName;
    @Column(nullable=false,length=255) private String packageName;
    @Column(nullable=false) private Integer durationMonths;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal agreedAmount;
    @Column(nullable=false) private LocalDate createdDate;
    private LocalDate expectedDate;
    @Column(nullable=false,unique=true,length=36) private String requestKey;
    @Column(nullable=false,length=255) private String createdBy;
}
