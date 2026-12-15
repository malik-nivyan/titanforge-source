package com.titanforge.gym.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
public record ObligationView(Integer obligationId,Integer memberId,String memberName,Integer membershipId,
        String packageName,Integer durationMonths,
        @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal agreedAmount,
        @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal receivedAmount,
        @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal remainingAmount,
        LocalDate createdDate,LocalDate expectedDate,String status,boolean overdue,String membershipStatus) {}
