package com.example.datn_su26.service;

import com.example.datn_su26.dto.MonthlyRevenueStatistics;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class MonthlyRevenueStatisticsService {

    private static final int MONTH_RANGE = 12;
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM/yyyy", Locale.ROOT);
    private static final Set<String> REVENUE_STATUSES = Set.of(
            HoaDonStatusService.CONFIRMED_STATUS,
            HoaDonStatusService.SHIPPING_STATUS,
            HoaDonStatusService.COMPLETED_STATUS);

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonTotalService hoaDonTotalService;

    public MonthlyRevenueStatisticsService(
            HoaDonRepository hoaDonRepository,
            HoaDonTotalService hoaDonTotalService) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonTotalService = hoaDonTotalService;
    }

    public List<MonthlyRevenueStatistics> getLastTwelveMonths() {
        Map<YearMonth, MonthlyAccumulator> statisticsByMonth = initializeMonthRange();
        for (HoaDon hoaDon : hoaDonRepository.findAllByOrderByIdDesc()) {
            if (hoaDon.getNgayTao() == null || !REVENUE_STATUSES.contains(hoaDon.getTrangThaiDon())) {
                continue;
            }

            YearMonth orderMonth = YearMonth.from(hoaDon.getNgayTao());
            MonthlyAccumulator accumulator = statisticsByMonth.get(orderMonth);
            if (accumulator == null) {
                continue;
            }

            BigDecimal subtotal = hoaDonTotalService.calculateSubtotal(hoaDon);
            BigDecimal discountAmount = hoaDonTotalService.calculateDiscountAmount(hoaDon.getMaGiamGia(), subtotal);
            BigDecimal productAmount = subtotal.subtract(discountAmount).max(BigDecimal.ZERO);
            BigDecimal shippingFee = hoaDon.getPhiVanChuyen() == null ? BigDecimal.ZERO : hoaDon.getPhiVanChuyen();
            accumulator.add(productAmount, shippingFee);
        }

        return statisticsByMonth.entrySet().stream()
                .map(entry -> entry.getValue().toView(entry.getKey()))
                .toList();
    }

    public MonthlyRevenueStatistics getCurrentMonth() {
        return getCurrentMonth(getLastTwelveMonths());
    }

    public MonthlyRevenueStatistics getCurrentMonth(List<MonthlyRevenueStatistics> monthlyRevenueStatistics) {
        return monthlyRevenueStatistics.stream()
                .findFirst()
                .orElseGet(() -> new MonthlyAccumulator().toView(YearMonth.now()));
    }

    private Map<YearMonth, MonthlyAccumulator> initializeMonthRange() {
        Map<YearMonth, MonthlyAccumulator> statisticsByMonth = new LinkedHashMap<>();
        YearMonth currentMonth = YearMonth.now();
        for (int index = 0; index < MONTH_RANGE; index++) {
            statisticsByMonth.put(currentMonth.minusMonths(index), new MonthlyAccumulator());
        }
        return statisticsByMonth;
    }

    private static final class MonthlyAccumulator {
        private BigDecimal productAmount = BigDecimal.ZERO;
        private BigDecimal shippingFee = BigDecimal.ZERO;

        void add(BigDecimal productAmount, BigDecimal shippingFee) {
            this.productAmount = this.productAmount.add(productAmount == null ? BigDecimal.ZERO : productAmount);
            this.shippingFee = this.shippingFee.add(shippingFee == null ? BigDecimal.ZERO : shippingFee);
        }

        MonthlyRevenueStatistics toView(YearMonth month) {
            BigDecimal totalAmount = productAmount.add(shippingFee);
            return new MonthlyRevenueStatistics(
                    month.toString(),
                    month.format(MONTH_FORMATTER),
                    productAmount,
                    shippingFee,
                    totalAmount);
        }
    }
}
