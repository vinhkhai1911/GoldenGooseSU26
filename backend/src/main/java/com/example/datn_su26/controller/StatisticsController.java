package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.MonthlyRevenueChartPoint;
import com.example.datn_su26.dto.MonthlyRevenueStatistics;
import com.example.datn_su26.dto.DashboardOverviewStatistics;
import com.example.datn_su26.dto.DailyRevenueChartPoint;
import com.example.datn_su26.dto.RevenueStatistics;
import com.example.datn_su26.dto.TopSellingProductStatistics;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.service.MonthlyRevenueStatisticsService;
import com.example.datn_su26.service.DashboardOverviewStatisticsService;
import com.example.datn_su26.service.RevenueExcelExportService;
import com.example.datn_su26.service.RevenueStatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StatisticsController {

    private static final int REVENUE_PAGE_SIZE = 10;
    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int LOW_STOCK_DISPLAY_LIMIT = 10;
    private static final int TOP_SELLING_PRODUCTS_DAYS = 30;

    private final MonthlyRevenueStatisticsService monthlyRevenueStatisticsService;
    private final DashboardOverviewStatisticsService dashboardOverviewStatisticsService;
    private final RevenueStatisticsService revenueStatisticsService;
    private final RevenueExcelExportService revenueExcelExportService;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;

    public StatisticsController(
            MonthlyRevenueStatisticsService monthlyRevenueStatisticsService,
            DashboardOverviewStatisticsService dashboardOverviewStatisticsService,
            RevenueStatisticsService revenueStatisticsService,
            RevenueExcelExportService revenueExcelExportService,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository) {
        this.monthlyRevenueStatisticsService = monthlyRevenueStatisticsService;
        this.dashboardOverviewStatisticsService = dashboardOverviewStatisticsService;
        this.revenueStatisticsService = revenueStatisticsService;
        this.revenueExcelExportService = revenueExcelExportService;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
    }

    @GetMapping({"/admin/thong-ke", "/nhan-vien/thong-ke"})
    public String monthlyRevenue(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Authentication authentication,
            HttpServletRequest request,
            @org.springframework.web.bind.annotation.RequestParam(name = "period", required = false) String period,
            @org.springframework.web.bind.annotation.RequestParam(name = "ngay", required = false)
                    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                    LocalDate ngay,
            @org.springframework.web.bind.annotation.RequestParam(name = "thang", required = false)
                    @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM")
                    YearMonth thang,
            @org.springframework.web.bind.annotation.RequestParam(name = "nam", required = false) Integer nam,
            @org.springframework.web.bind.annotation.RequestParam(name = "page", defaultValue = "1") int page,
            @org.springframework.web.bind.annotation.RequestParam(name = "tuNgay", required = false)
                    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                    LocalDate tuNgay,
            @org.springframework.web.bind.annotation.RequestParam(name = "denNgay", required = false)
                    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                    LocalDate denNgay,
            @org.springframework.web.bind.annotation.RequestParam(name = "showRangeChart", required = false)
                    Boolean showRangeChart,
            Model model) {
        List<MonthlyRevenueStatistics> monthlyRevenueStatistics = monthlyRevenueStatisticsService.getLastTwelveMonths();
        MonthlyRevenueStatistics currentMonthStatistics =
                monthlyRevenueStatisticsService.getCurrentMonth(monthlyRevenueStatistics);
        List<MonthlyRevenueChartPoint> monthlyRevenueChart =
                monthlyRevenueStatisticsService.getChartPoints(monthlyRevenueStatistics);
        List<TopSellingProductStatistics> topSellingProducts = hoaDonChiTietRepository
                .findTopSellingProducts("HOAN_THANH", LocalDateTime.now().minusDays(TOP_SELLING_PRODUCTS_DAYS))
                .stream()
                .limit(10)
                .toList();
        List<com.example.datn_su26.entity.SanPhamChiTiet> lowStockProducts = sanPhamChiTietRepository
                .findLowStockVariants(LOW_STOCK_THRESHOLD)
                .stream()
                .limit(LOW_STOCK_DISPLAY_LIMIT)
                .toList();
        boolean staffView = request.getRequestURI().startsWith("/nhan-vien");
        String normalizedPeriod = revenueStatisticsService.normalizePeriodType(period);
        RevenueStatistics filteredRevenue = revenueStatisticsService.getStatistics(
                normalizedPeriod, ngay, thang, nam, page, REVENUE_PAGE_SIZE);
        DashboardOverviewStatistics overviewStatistics = dashboardOverviewStatisticsService.getOverview(tuNgay, denNgay);
        boolean showRangeRevenueChart = Boolean.TRUE.equals(showRangeChart);
        List<DailyRevenueChartPoint> dailyRevenueChart = showRangeRevenueChart
                ? dashboardOverviewStatisticsService.getDailyRevenueChart(
                        overviewStatistics.fromDate(), overviewStatistics.toDate())
                : List.of();

        String displayEmail = resolveEmail(userDetails, authentication);
        String displayName = !staffView && "admin@goldgoose.com".equalsIgnoreCase(displayEmail)
                ? "Admin Gold Goose"
                : resolveDisplayName(userDetails, authentication);

        model.addAttribute("currentUser", userDetails);
        model.addAttribute("displayName", displayName);
        model.addAttribute("displayEmail", displayEmail);
        model.addAttribute("staffView", staffView);
        model.addAttribute("dashboardUrl", staffView ? "/nhan-vien" : "/admin");
        model.addAttribute("statisticsUrl", staffView ? "/nhan-vien/thong-ke" : "/admin/thong-ke");
        model.addAttribute("statisticsExportUrl", staffView ? "/nhan-vien/thong-ke/xuat-excel" : "/admin/thong-ke/xuat-excel");
        model.addAttribute("portalLabel", staffView ? "Nhân viên" : "Admin");
        model.addAttribute("currentMonthStatistics", currentMonthStatistics);
        model.addAttribute("monthlyRevenueStatistics", monthlyRevenueStatistics);
        model.addAttribute("monthlyRevenueChart", monthlyRevenueChart);
        model.addAttribute("topSellingProducts", topSellingProducts);
        model.addAttribute("topSellingProductsDays", TOP_SELLING_PRODUCTS_DAYS);
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("lowStockThreshold", LOW_STOCK_THRESHOLD);
        model.addAttribute("revenueStatistics", filteredRevenue);
        model.addAttribute("overviewStatistics", overviewStatistics);
        model.addAttribute("showRangeRevenueChart", showRangeRevenueChart);
        model.addAttribute("dailyRevenueChartLabels", dailyRevenueChart.stream()
                .map(point -> point.date().format(DateTimeFormatter.ofPattern("dd/MM")))
                .toList());
        model.addAttribute("dailyRevenueChartRevenues", dailyRevenueChart.stream()
                .map(point -> point.revenue().doubleValue())
                .toList());
        model.addAttribute("dailyRevenueChartOrderCounts", dailyRevenueChart.stream()
                .map(DailyRevenueChartPoint::orderCount)
                .toList());
        model.addAttribute("periodType", normalizedPeriod);
        model.addAttribute("selectedDate", ngay == null ? LocalDate.now() : ngay);
        model.addAttribute("selectedMonth", thang == null ? YearMonth.now() : thang);
        model.addAttribute("selectedYear", nam == null ? LocalDate.now().getYear() : nam);
        model.addAttribute("years", IntStream.rangeClosed(LocalDate.now().getYear() - 5, LocalDate.now().getYear() + 1)
                .boxed()
                .toList());
        model.addAttribute("previousRevenuePage", Math.max(1, filteredRevenue.currentPage() - 1));
        model.addAttribute("nextRevenuePage", Math.min(filteredRevenue.totalPages(), filteredRevenue.currentPage() + 1));
        return "admin/thong-ke/index";
    }

    @GetMapping({"/admin/thong-ke/xuat-excel", "/nhan-vien/thong-ke/xuat-excel"})
    public void exportRevenueExcel(
            @org.springframework.web.bind.annotation.RequestParam(name = "period", required = false) String period,
            @org.springframework.web.bind.annotation.RequestParam(name = "ngay", required = false)
                    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                    LocalDate ngay,
            @org.springframework.web.bind.annotation.RequestParam(name = "thang", required = false)
                    @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM")
                    YearMonth thang,
            @org.springframework.web.bind.annotation.RequestParam(name = "nam", required = false) Integer nam,
            HttpServletResponse response) throws IOException {
        RevenueStatistics statistics = revenueStatisticsService.getStatistics(
                revenueStatisticsService.normalizePeriodType(period), ngay, thang, nam);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=bao-cao-doanh-thu.xlsx");
        revenueExcelExportService.write(statistics, response.getOutputStream());
    }

    private String resolveDisplayName(SneakerUserDetails userDetails, Authentication authentication) {
        if (userDetails != null && StringUtils.hasText(userDetails.getHoTen())) {
            return userDetails.getHoTen();
        }
        return authentication == null ? "Người dùng" : authentication.getName();
    }

    private String resolveEmail(SneakerUserDetails userDetails, Authentication authentication) {
        if (userDetails != null && StringUtils.hasText(userDetails.getUsername())) {
            return userDetails.getUsername();
        }
        return authentication == null ? "" : authentication.getName();
    }
}
