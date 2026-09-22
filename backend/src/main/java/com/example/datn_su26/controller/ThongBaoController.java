package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.service.ShoppingChatbotInteractionService;
import com.example.datn_su26.service.ThongBaoService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ThongBaoController {

    private final ThongBaoService thongBaoService;
    private final ShoppingChatbotInteractionService shoppingChatbotInteractionService;
    private final NguoiDungRepository nguoiDungRepository;

    public ThongBaoController(
            ThongBaoService thongBaoService,
            ShoppingChatbotInteractionService shoppingChatbotInteractionService,
            NguoiDungRepository nguoiDungRepository) {
        this.thongBaoService = thongBaoService;
        this.shoppingChatbotInteractionService = shoppingChatbotInteractionService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping("/admin/thong-bao")
    public Map<String, Object> adminNotifications() {
        List<Map<String, Object>> notifications = thongBaoService.adminNotifications();
        return Map.of(
                "unreadCount", thongBaoService.unreadCount(notifications),
                "notifications", notifications);
    }

    @GetMapping("/admin/thong-bao/{id}/doc")
    public Map<String, Object> markAdminNotificationRead(@PathVariable Integer id) {
        thongBaoService.markRead(id);
        return Map.of("success", true);
    }

    @GetMapping("/mua-hang/thong-bao")
    public Map<String, Object> customerNotifications(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request) {
        NguoiDung customer = findCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);
        List<Map<String, Object>> notifications = new ArrayList<>(
                thongBaoService.customerNotifications(customer, clientKey));
        long chatUnreadCount = shoppingChatbotInteractionService.adminUnreadCount(customer, clientKey);
        if (chatUnreadCount > 0) {
            notifications.add(0, Map.of(
                    "id", "",
                    "type", "CHAT",
                    "title", "Gold Goose vừa gửi tin nhắn",
                    "content", chatUnreadCount + " tin nhắn chưa đọc",
                    "url", "",
                    "unread", true,
                    "createdAt", ""));
        }
        return Map.of(
                "canChatAdmin", customer != null,
                "unreadCount", thongBaoService.unreadCount(notifications),
                "notifications", notifications);
    }

    @GetMapping("/mua-hang/thong-bao/{id}/doc")
    public Map<String, Object> markCustomerNotificationRead(@PathVariable Integer id) {
        thongBaoService.markRead(id);
        return Map.of("success", true);
    }

    private NguoiDung findCustomer(SneakerUserDetails userDetails) {
        if (userDetails == null || !"KHACH_HANG".equals(userDetails.getRoleCode())) {
            return null;
        }
        return nguoiDungRepository.findById(userDetails.getId()).orElse(null);
    }
}
