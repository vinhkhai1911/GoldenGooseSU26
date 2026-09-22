package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.datn_su26.dto.RevenueStatistics;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.RevenueExcelExportService;
import com.example.datn_su26.service.RevenueStatisticsService;
import com.example.datn_su26.util.ThanhToanOptions;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

class RevenueStatisticsServiceTests {

    @Test
    void separatesCashAndTransfersForSelectedMonth() {
        HoaDonRepository repository = mock(HoaDonRepository.class);
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(
                invoice(1, "2026-08-12T10:00", HoaDonStatusService.CONFIRMED_STATUS,
                        ThanhToanOptions.CASH, "100000"),
                invoice(2, "2026-08-14T10:00", HoaDonStatusService.SHIPPING_STATUS,
                        ThanhToanOptions.QR_CODE, "250000"),
                invoice(3, "2026-08-16T10:00", HoaDonStatusService.CANCELLED_STATUS,
                        ThanhToanOptions.CASH, "900000"),
                invoice(4, "2026-07-30T10:00", HoaDonStatusService.COMPLETED_STATUS,
                        ThanhToanOptions.CASH, "300000")));

        RevenueStatistics statistics = new RevenueStatisticsService(repository)
                .getStatistics(RevenueStatisticsService.MONTH, null, YearMonth.of(2026, 8), null);

        assertThat(statistics.invoiceCount()).isEqualTo(2);
        assertThat(statistics.cashAmount()).isEqualByComparingTo("100000");
        assertThat(statistics.transferAmount()).isEqualByComparingTo("250000");
        assertThat(statistics.totalAmount()).isEqualByComparingTo("350000");

        RevenueStatistics secondPage = new RevenueStatisticsService(repository)
                .getStatistics(RevenueStatisticsService.MONTH, null, YearMonth.of(2026, 8), null, 2, 1);
        assertThat(secondPage.totalPages()).isEqualTo(2);
        assertThat(secondPage.currentPage()).isEqualTo(2);
        assertThat(secondPage.invoices()).singleElement().extracting(invoice -> invoice.invoiceId()).isEqualTo(2);
    }

    @Test
    void exportsAReadableExcelWorkbook() throws Exception {
        RevenueStatistics statistics = new RevenueStatistics(
                "Ngày 12/08/2026", java.time.LocalDate.of(2026, 8, 12), java.time.LocalDate.of(2026, 8, 12), 1, 1, 0,
                new BigDecimal("100000"), BigDecimal.ZERO, new BigDecimal("100000"),
                1, 1, 10,
                List.of(new com.example.datn_su26.dto.RevenueInvoiceRow(
                        10, LocalDateTime.of(2026, 8, 12, 10, 0), ThanhToanOptions.CASH, "Tiền mặt",
                        new BigDecimal("100000"))));
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        new RevenueExcelExportService().write(statistics, output);

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()))) {
            assertThat(workbook.getSheet("Tổng hợp")).isNotNull();
            assertThat(workbook.getSheet("Chi tiết hóa đơn").getLastRowNum()).isEqualTo(1);
        }
    }

    private HoaDon invoice(int id, String createdAt, String status, String paymentMethod, String amount) {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setId(id);
        hoaDon.setNgayTao(LocalDateTime.parse(createdAt));
        hoaDon.setTrangThaiDon(status);
        hoaDon.setPhuongThucThanhToan(paymentMethod);
        hoaDon.setTongTien(new BigDecimal(amount));
        return hoaDon;
    }
}
