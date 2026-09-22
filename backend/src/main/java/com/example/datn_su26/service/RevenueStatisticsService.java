package com.example.datn_su26.service;

import com.example.datn_su26.dto.RevenueInvoiceRow;
import com.example.datn_su26.dto.RevenueStatistics;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class RevenueStatisticsService {

    public static final String DAY = "NGAY";
    public static final String MONTH = "THANG";
    public static final String YEAR = "NAM";

    private static final Set<String> REVENUE_STATUSES = Set.of(
            HoaDonStatusService.CONFIRMED_STATUS,
            HoaDonStatusService.SHIPPING_STATUS,
            HoaDonStatusService.COMPLETED_STATUS);

    private final HoaDonRepository hoaDonRepository;

    public RevenueStatisticsService(HoaDonRepository hoaDonRepository) {
        this.hoaDonRepository = hoaDonRepository;
    }

    public RevenueStatistics getStatistics(String periodType, LocalDate day, YearMonth month, Integer year) {
        return buildStatistics(periodType, day, month, year, 1, Integer.MAX_VALUE);
    }

    public RevenueStatistics getStatistics(
            String periodType, LocalDate day, YearMonth month, Integer year, int page, int pageSize) {
        return buildStatistics(periodType, day, month, year, page, pageSize);
    }

    private RevenueStatistics buildStatistics(
            String periodType, LocalDate day, YearMonth month, Integer year, int page, int pageSize) {
        Period period = resolvePeriod(periodType, day, month, year);
        BigDecimal cashAmount = BigDecimal.ZERO;
        BigDecimal transferAmount = BigDecimal.ZERO;
        long cashInvoiceCount = 0;
        long transferInvoiceCount = 0;
        List<RevenueInvoiceRow> invoices = new ArrayList<>();

        for (HoaDon hoaDon : hoaDonRepository.findAllByOrderByIdDesc()) {
            if (!isRevenueInvoiceInPeriod(hoaDon, period)) {
                continue;
            }
            BigDecimal amount = nonNegative(hoaDon.getTongTien());
            boolean cash = ThanhToanOptions.CASH.equals(hoaDon.getPhuongThucThanhToan());
            if (cash) {
                cashAmount = cashAmount.add(amount);
                cashInvoiceCount++;
            } else {
                // QR and any future bank-transfer methods are reported as chuyển khoản.
                transferAmount = transferAmount.add(amount);
                transferInvoiceCount++;
            }
            invoices.add(new RevenueInvoiceRow(
                    hoaDon.getId(),
                    hoaDon.getNgayTao(),
                    hoaDon.getPhuongThucThanhToan(),
                    cash ? "Tiền mặt" : "Chuyển khoản",
                    amount));
        }

        int safePageSize = Math.max(1, pageSize);
        int totalPages = Math.max(1, (int) Math.ceil((double) invoices.size() / safePageSize));
        int currentPage = Math.min(Math.max(1, page), totalPages);
        int fromIndex = Math.min((currentPage - 1) * safePageSize, invoices.size());
        int toIndex = Math.min(fromIndex + safePageSize, invoices.size());
        List<RevenueInvoiceRow> pageInvoices = invoices.subList(fromIndex, toIndex);

        return new RevenueStatistics(
                period.label(),
                period.fromDate(),
                period.toDate(),
                invoices.size(),
                cashInvoiceCount,
                transferInvoiceCount,
                cashAmount,
                transferAmount,
                cashAmount.add(transferAmount),
                currentPage,
                totalPages,
                safePageSize,
                List.copyOf(pageInvoices));
    }

    public String normalizePeriodType(String periodType) {
        return DAY.equals(periodType) || YEAR.equals(periodType) ? periodType : MONTH;
    }

    private boolean isRevenueInvoiceInPeriod(HoaDon hoaDon, Period period) {
        if (hoaDon.getNgayTao() == null || !REVENUE_STATUSES.contains(hoaDon.getTrangThaiDon())) {
            return false;
        }
        LocalDateTime from = period.fromDate().atStartOfDay();
        LocalDateTime until = period.toDate().plusDays(1).atStartOfDay();
        return !hoaDon.getNgayTao().isBefore(from) && hoaDon.getNgayTao().isBefore(until);
    }

    private Period resolvePeriod(String periodType, LocalDate day, YearMonth month, Integer year) {
        String normalizedType = normalizePeriodType(periodType);
        if (DAY.equals(normalizedType)) {
            LocalDate selectedDay = day == null ? LocalDate.now() : day;
            return new Period(selectedDay, selectedDay,
                    "Ngày " + selectedDay.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)));
        }
        if (YEAR.equals(normalizedType)) {
            int selectedYear = year == null || year < 2000 || year > 9999 ? LocalDate.now().getYear() : year;
            return new Period(LocalDate.of(selectedYear, 1, 1), LocalDate.of(selectedYear, 12, 31),
                    "Năm " + selectedYear);
        }
        YearMonth selectedMonth = month == null ? YearMonth.now() : month;
        return new Period(selectedMonth.atDay(1), selectedMonth.atEndOfMonth(),
                "Tháng " + selectedMonth.format(DateTimeFormatter.ofPattern("MM/yyyy", Locale.ROOT)));
    }

    private BigDecimal nonNegative(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.max(BigDecimal.ZERO);
    }

    private record Period(LocalDate fromDate, LocalDate toDate, String label) {
    }
}
