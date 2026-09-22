package com.example.datn_su26.dto;

import java.math.BigDecimal;

public record ShippingCalculationRequest(
        Integer provinceId,
        Integer districtId,
        Integer wardId,
        BigDecimal orderAmount,
        BigDecimal totalWeight,
        String shippingMethod) {
}
