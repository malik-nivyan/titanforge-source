package com.titanforge.gym.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
/** Append-only application audit. No public mutation or deletion API. */
@Entity @Table(name="payment_audit") @Getter @Setter @NoArgsConstructor
public class PaymentAudit {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long auditId;
    @Column(nullable=false) private Integer obligationId;
    private Integer paymentId;
    @Column(nullable=false,length=40) private String eventType;
    @Column(nullable=false,length=255) private String actor;
    @Column(nullable=false) private Instant occurredAt;
    private java.time.LocalDate expectedDate;
}
