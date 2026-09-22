package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DashboardOverviewStatistics(
        long activeProductCount,
        long completedOrderCount,
        long userCount,
        BigDecimal todayRevenue,
        BigDecimal monthRevenue,
        BigDecimal yearRevenue,
        BigDecimal selectedRangeRevenue,
        LocalDate fromDate,
        LocalDate toDate) {
}
