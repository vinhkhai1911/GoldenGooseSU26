package com.example.datn_su26.dto;

import java.math.BigDecimal;

public record TopSellingProductStatistics(
        Integer productId,
        String productName,
        String brandName,
        long soldQuantity,
        BigDecimal revenue) {
}
