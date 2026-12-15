package com.titanforge.gym.dto;
import com.titanforge.gym.model.Payment;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ManualReceiptView(Integer paymentId,Integer memberId,Integer obligationId,
 @JsonFormat(shape=JsonFormat.Shape.STRING) BigDecimal amount,LocalDate paymentDate,String paymentMethod,
 String status,Boolean deleted,String reference,String source,String recordedBy,String entryMode,LocalDate expectedDate) {
 public static ManualReceiptView of(Payment p){return new ManualReceiptView(p.getPaymentId(),p.getMemberId(),p.getObligationId(),p.getAmount(),p.getPaymentDate(),p.getPaymentMethod(),p.getStatus(),p.getDeleted(),p.getReference(),p.getSource(),p.getRecordedBy(),p.getEntryMode(),p.getExpectedDate());}
}
