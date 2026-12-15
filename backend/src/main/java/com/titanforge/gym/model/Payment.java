package com.titanforge.gym.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

@Entity
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Payment_id")
    private Integer paymentId;

    @Column(name = "Member_id", nullable = false)
    private Integer memberId;

    @Column(precision = 19, scale = 2, name = "Amount")
    private BigDecimal amount;

    @Column(name = "Payment_date")
    private LocalDate paymentDate;

    @Column(name = "Payment_method")
    private String paymentMethod;

    @Column(name = "Status")
    private String status;

    @Column(name = "Deleted")
    private Boolean deleted;

    @JsonProperty(access=JsonProperty.Access.READ_ONLY)
    @Column(name="Request_key", unique=true, length=36)
    private String requestKey;
    @JsonProperty(access=JsonProperty.Access.READ_ONLY) @Column(length=10) private String entryMode;
    @JsonProperty(access=JsonProperty.Access.READ_ONLY) private LocalDate expectedDate;
    @JsonProperty(access=JsonProperty.Access.READ_ONLY) private Integer obligationId;
    @JsonProperty(access=JsonProperty.Access.READ_ONLY) @Column(unique=true,length=36) private String reference;
    @JsonProperty(access=JsonProperty.Access.READ_ONLY) @Column(length=20) private String source;
    @JsonProperty(access=JsonProperty.Access.READ_ONLY) @Column(length=255) private String recordedBy;
}