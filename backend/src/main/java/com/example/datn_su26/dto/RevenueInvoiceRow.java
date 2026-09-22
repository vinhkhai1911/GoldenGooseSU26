package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RevenueInvoiceRow(
        Integer invoiceId,
        LocalDateTime createdAt,
        String paymentMethod,
        String paymentMethodLabel,
        BigDecimal amount) {
}
