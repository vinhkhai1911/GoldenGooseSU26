package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RevenueStatistics(
        String periodLabel,
        LocalDate fromDate,
        LocalDate toDate,
        long invoiceCount,
        long cashInvoiceCount,
        long transferInvoiceCount,
        BigDecimal cashAmount,
        BigDecimal transferAmount,
        BigDecimal totalAmount,
        int currentPage,
        int totalPages,
        int pageSize,
        List<RevenueInvoiceRow> invoices) {
}
