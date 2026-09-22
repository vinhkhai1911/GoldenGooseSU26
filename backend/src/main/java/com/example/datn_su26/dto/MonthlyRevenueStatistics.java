package com.example.datn_su26.dto;

import java.math.BigDecimal;

public record MonthlyRevenueStatistics(
        String monthKey,
        String monthLabel,
        BigDecimal productAmount,
        BigDecimal shippingFee,
        BigDecimal totalAmount) {
}
