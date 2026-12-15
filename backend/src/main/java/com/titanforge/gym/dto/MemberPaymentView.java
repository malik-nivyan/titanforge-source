package com.titanforge.gym.dto;
import java.math.BigDecimal;import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
/** Member-safe platform receipt: no staff identity, email, audit journal or legacy member ID. */
public record MemberPaymentView(Integer paymentId,Integer subscriptionId,String planName,
 @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal agreedAmount,
 @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal verifiedAmount,
 @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal outstandingAmount,
 String status,LocalDate paymentDate,String paymentMethod,String receiptReference,LocalDate startDate,LocalDate endDate,String membershipStatus) {}
