package com.example.datn_su26.service;

import com.example.datn_su26.dto.DashboardOverviewStatistics;
import com.example.datn_su26.dto.DailyRevenueChartPoint;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class DashboardOverviewStatisticsService {

    private static final Set<String> REVENUE_STATUSES = Set.of(
            HoaDonStatusService.CONFIRMED_STATUS,
            HoaDonStatusService.SHIPPING_STATUS,
            HoaDonStatusService.COMPLETED_STATUS);

    private final HoaDonRepository hoaDonRepository;
    private final SanPhamRepository sanPhamRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public DashboardOverviewStatisticsService(
            HoaDonRepository hoaDonRepository,
            SanPhamRepository sanPhamRepository,
            NguoiDungRepository nguoiDungRepository) {
        this.hoaDonRepository = hoaDonRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    public DashboardOverviewStatistics getOverview(LocalDate fromDate, LocalDate toDate) {
        LocalDate today = LocalDate.now();
        LocalDate from = fromDate == null ? YearMonth.now().atDay(1) : fromDate;
        LocalDate to = toDate == null ? today : toDate;
        if (from.isAfter(to)) {
            LocalDate temporary = from;
            from = to;
            to = temporary;
        }

        List<HoaDon> invoices = hoaDonRepository.findAllByOrderByIdDesc();
        return new DashboardOverviewStatistics(
                sanPhamRepository.findActiveForStorefront().size(),
                invoices.stream().filter(invoice -> HoaDonStatusService.COMPLETED_STATUS.equals(invoice.getTrangThaiDon())).count(),
                nguoiDungRepository.count(),
                sumRevenue(invoices, today, today),
                sumRevenue(invoices, YearMonth.now().atDay(1), YearMonth.now().atEndOfMonth()),
                sumRevenue(invoices, LocalDate.of(today.getYear(), 1, 1), LocalDate.of(today.getYear(), 12, 31)),
                sumRevenue(invoices, from, to),
                from,
                to);
    }

    public List<DailyRevenueChartPoint> getDailyRevenueChart(LocalDate fromDate, LocalDate toDate) {
        Map<LocalDate, DailyRevenueAccumulator> statisticsByDate = new LinkedHashMap<>();
        for (LocalDate date = fromDate; !date.isAfter(toDate); date = date.plusDays(1)) {
            statisticsByDate.put(date, new DailyRevenueAccumulator());
        }

        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime until = toDate.plusDays(1).atStartOfDay();
        for (HoaDon invoice : hoaDonRepository.findAllByOrderByIdDesc()) {
            if (invoice.getNgayTao() == null
                    || !REVENUE_STATUSES.contains(invoice.getTrangThaiDon())
                    || invoice.getNgayTao().isBefore(from)
                    || !invoice.getNgayTao().isBefore(until)) {
                continue;
            }

            DailyRevenueAccumulator accumulator = statisticsByDate.get(invoice.getNgayTao().toLocalDate());
            if (accumulator != null) {
                accumulator.add(invoice.getTongTien());
            }
        }

        return statisticsByDate.entrySet().stream()
                .map(entry -> new DailyRevenueChartPoint(
                        entry.getKey(), entry.getValue().revenue, entry.getValue().orderCount))
                .toList();
    }

    private BigDecimal sumRevenue(List<HoaDon> invoices, LocalDate fromDate, LocalDate toDate) {
        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime until = toDate.plusDays(1).atStartOfDay();
        return invoices.stream()
                .filter(invoice -> invoice.getNgayTao() != null)
                .filter(invoice -> REVENUE_STATUSES.contains(invoice.getTrangThaiDon()))
                .filter(invoice -> !invoice.getNgayTao().isBefore(from) && invoice.getNgayTao().isBefore(until))
                .map(invoice -> invoice.getTongTien() == null ? BigDecimal.ZERO : invoice.getTongTien().max(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static final class DailyRevenueAccumulator {
        private BigDecimal revenue = BigDecimal.ZERO;
        private long orderCount;

        private void add(BigDecimal amount) {
            revenue = revenue.add(amount == null ? BigDecimal.ZERO : amount.max(BigDecimal.ZERO));
            orderCount++;
        }
    }
}
