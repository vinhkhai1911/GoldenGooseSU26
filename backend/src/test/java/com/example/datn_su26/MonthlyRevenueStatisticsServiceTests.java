package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.example.datn_su26.dto.MonthlyRevenueChartPoint;
import com.example.datn_su26.dto.MonthlyRevenueStatistics;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.MonthlyRevenueStatisticsService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MonthlyRevenueStatisticsServiceTests {

    @Mock
    private HoaDonRepository hoaDonRepository;

    @Test
    void monthlyStatisticsSeparatesProductAmountAfterDiscountAndShippingFee() {
        HoaDon invoice = new HoaDon();
        invoice.setTrangThaiDon(HoaDonStatusService.COMPLETED_STATUS);
        invoice.setPhiVanChuyen(new BigDecimal("30000"));
        invoice.setTongTien(new BigDecimal("930000"));
        invoice.setNgayTao(LocalDateTime.now());

        when(hoaDonRepository.findAllByOrderByIdDesc()).thenReturn(List.of(invoice));

        MonthlyRevenueStatisticsService statisticsService =
                new MonthlyRevenueStatisticsService(hoaDonRepository);

        MonthlyRevenueStatistics currentMonth = statisticsService.getCurrentMonth(
                statisticsService.getLastTwelveMonths());

        assertThat(currentMonth.productAmount()).isEqualByComparingTo(new BigDecimal("900000"));
        assertThat(currentMonth.shippingFee()).isEqualByComparingTo(new BigDecimal("30000"));
        assertThat(currentMonth.totalAmount()).isEqualByComparingTo(new BigDecimal("930000"));
    }

    @Test
    void monthlyRevenueChartPointsAreChronologicalAndScaledByLargestMonth() {
        MonthlyRevenueStatistics newestMonth = new MonthlyRevenueStatistics(
                "2026-07",
                "07/2026",
                new BigDecimal("800000"),
                new BigDecimal("200000"),
                new BigDecimal("600000"));
        MonthlyRevenueStatistics olderMonth = new MonthlyRevenueStatistics(
                "2026-06",
                "06/2026",
                new BigDecimal("250000"),
                new BigDecimal("50000"),
                new BigDecimal("200000"));

        MonthlyRevenueStatisticsService statisticsService =
                new MonthlyRevenueStatisticsService(hoaDonRepository);

        List<MonthlyRevenueChartPoint> chartPoints = statisticsService.getChartPoints(List.of(newestMonth, olderMonth));

        assertThat(chartPoints).hasSize(2);
        assertThat(chartPoints.get(0).monthLabel()).isEqualTo("06/2026");
        assertThat(chartPoints.get(0).totalHeightPercent()).isEqualTo(33);
        assertThat(chartPoints.get(1).monthLabel()).isEqualTo("07/2026");
        assertThat(chartPoints.get(1).totalHeightPercent()).isEqualTo(100);
    }
}
