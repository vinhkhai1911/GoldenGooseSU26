package com.example.datn_su26.dto;

import java.math.BigDecimal;

public record MonthlyRevenueChartPoint(
        String monthLabel,
        BigDecimal productAmount,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        int totalHeightPercent) {
}
