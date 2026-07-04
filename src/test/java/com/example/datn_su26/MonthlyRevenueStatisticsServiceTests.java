package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.example.datn_su26.dto.MonthlyRevenueStatistics;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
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

    @Mock
    private HoaDonTotalService hoaDonTotalService;

    @Test
    void monthlyStatisticsSeparatesProductAmountAfterDiscountAndShippingFee() {
        HoaDon invoice = new HoaDon();
        invoice.setTrangThaiDon(HoaDonStatusService.COMPLETED_STATUS);
        invoice.setPhiVanChuyen(new BigDecimal("30000"));
        invoice.setNgayTao(LocalDateTime.now());

        when(hoaDonRepository.findAllByOrderByIdDesc()).thenReturn(List.of(invoice));
        when(hoaDonTotalService.calculateSubtotal(invoice)).thenReturn(new BigDecimal("1000000"));
        when(hoaDonTotalService.calculateDiscountAmount(null, new BigDecimal("1000000")))
                .thenReturn(new BigDecimal("100000"));

        MonthlyRevenueStatisticsService statisticsService =
                new MonthlyRevenueStatisticsService(hoaDonRepository, hoaDonTotalService);

        MonthlyRevenueStatistics currentMonth = statisticsService.getCurrentMonth(
                statisticsService.getLastTwelveMonths());

        assertThat(currentMonth.productAmount()).isEqualByComparingTo(new BigDecimal("900000"));
        assertThat(currentMonth.shippingFee()).isEqualByComparingTo(new BigDecimal("30000"));
        assertThat(currentMonth.totalAmount()).isEqualByComparingTo(new BigDecimal("930000"));
    }
}
