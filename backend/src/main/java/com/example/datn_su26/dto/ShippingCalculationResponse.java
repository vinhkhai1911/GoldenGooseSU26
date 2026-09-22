package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ShippingCalculationResponse(
        BigDecimal originalShippingFee,
        BigDecimal shippingDiscount,
        BigDecimal finalShippingFee,
        String shippingMethod,
        LocalDate estimatedDeliveryFrom,
        LocalDate estimatedDeliveryTo,
        String message) {
}
