package com.titanforge.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DashboardStats {
    private long totalMembers;
    private long activeMembers;
    private long expiredActiveCount;
    private java.math.BigDecimal paidRevenue;
    private java.math.BigDecimal pendingRevenue;
    private java.math.BigDecimal platformPaidRevenue;
    private java.math.BigDecimal platformPendingRevenue;
    private java.math.BigDecimal packageObligations;
    private java.math.BigDecimal obligationReceipts;
    private java.math.BigDecimal outstandingReceivables;
}
