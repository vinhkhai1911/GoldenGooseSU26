package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.MonthlyRevenueStatistics;
import com.example.datn_su26.service.MonthlyRevenueStatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StatisticsController {

    private final MonthlyRevenueStatisticsService monthlyRevenueStatisticsService;

    public StatisticsController(MonthlyRevenueStatisticsService monthlyRevenueStatisticsService) {
        this.monthlyRevenueStatisticsService = monthlyRevenueStatisticsService;
    }

    @GetMapping({"/admin/thong-ke", "/nhan-vien/thong-ke"})
    public String monthlyRevenue(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Authentication authentication,
            HttpServletRequest request,
            Model model) {
        List<MonthlyRevenueStatistics> monthlyRevenueStatistics = monthlyRevenueStatisticsService.getLastTwelveMonths();
        MonthlyRevenueStatistics currentMonthStatistics =
                monthlyRevenueStatisticsService.getCurrentMonth(monthlyRevenueStatistics);
        boolean staffView = request.getRequestURI().startsWith("/nhan-vien");

        model.addAttribute("currentUser", userDetails);
        model.addAttribute("displayName", resolveDisplayName(userDetails, authentication));
        model.addAttribute("displayEmail", resolveEmail(userDetails, authentication));
        model.addAttribute("staffView", staffView);
        model.addAttribute("dashboardUrl", staffView ? "/nhan-vien" : "/admin");
        model.addAttribute("statisticsUrl", staffView ? "/nhan-vien/thong-ke" : "/admin/thong-ke");
        model.addAttribute("portalLabel", staffView ? "Nhân viên" : "Admin");
        model.addAttribute("currentMonthStatistics", currentMonthStatistics);
        model.addAttribute("monthlyRevenueStatistics", monthlyRevenueStatistics);
        return "admin/thong-ke/index";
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
