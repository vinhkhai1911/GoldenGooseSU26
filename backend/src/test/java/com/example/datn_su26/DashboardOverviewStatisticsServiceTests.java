package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.DashboardOverviewStatisticsService;
import com.example.datn_su26.service.HoaDonStatusService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DashboardOverviewStatisticsServiceTests {

    @Test
    void dailyChartIncludesEverySelectedDayAndOnlyValidRevenueOrders() {
        HoaDonRepository hoaDonRepository = mock(HoaDonRepository.class);
        when(hoaDonRepository.findAllByOrderByIdDesc()).thenReturn(List.of(
                invoice("2026-08-10T10:00", HoaDonStatusService.CONFIRMED_STATUS, "120000"),
                invoice("2026-08-10T15:00", HoaDonStatusService.COMPLETED_STATUS, "80000"),
                invoice("2026-08-11T11:00", HoaDonStatusService.CANCELLED_STATUS, "500000")));

        DashboardOverviewStatisticsService service = new DashboardOverviewStatisticsService(
                hoaDonRepository, mock(SanPhamRepository.class), mock(NguoiDungRepository.class));

        assertThat(service.getDailyRevenueChart(LocalDate.of(2026, 8, 10), LocalDate.of(2026, 8, 12)))
                .extracting(point -> point.date() + ":" + point.orderCount() + ":" + point.revenue())
                .containsExactly(
                        "2026-08-10:2:200000",
                        "2026-08-11:0:0",
                        "2026-08-12:0:0");
    }

    private HoaDon invoice(String createdAt, String status, String amount) {
        HoaDon invoice = new HoaDon();
        invoice.setNgayTao(LocalDateTime.parse(createdAt));
        invoice.setTrangThaiDon(status);
        invoice.setTongTien(new BigDecimal(amount));
        return invoice;
    }
}
