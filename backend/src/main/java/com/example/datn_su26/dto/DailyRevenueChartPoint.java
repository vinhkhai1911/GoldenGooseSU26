package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyRevenueChartPoint(
        LocalDate date,
        BigDecimal revenue,
        long orderCount) {
}
