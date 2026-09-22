package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.ChatHistoryResponse;
import com.example.datn_su26.dto.ChatbotRecommendationResponse;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.service.ShoppingChatbotInteractionService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShoppingChatbotController {

    private final ShoppingChatbotInteractionService shoppingChatbotInteractionService;
    private final NguoiDungRepository nguoiDungRepository;

    public ShoppingChatbotController(
            ShoppingChatbotInteractionService shoppingChatbotInteractionService,
            NguoiDungRepository nguoiDungRepository) {
        this.shoppingChatbotInteractionService = shoppingChatbotInteractionService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping("/mua-hang/chatbot/goi-y")
    public ChatbotRecommendationResponse recommend(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "message", required = false) String message,
            HttpServletRequest request) {
        return shoppingChatbotInteractionService.handleBotMessage(
                findCustomer(userDetails),
                ShoppingClientContext.resolveOrCreateClientKey(request),
                message);
    }

    @GetMapping("/mua-hang/chatbot/lich-su")
    public ChatHistoryResponse history(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request) {
        return shoppingChatbotInteractionService.history(
                findCustomer(userDetails),
                ShoppingClientContext.resolveOrCreateClientKey(request));
    }

    @GetMapping("/mua-hang/chatbot/trang-thai")
    public Map<String, Object> status(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request) {
        NguoiDung customer = findCustomer(userDetails);
        return Map.of(
                "canChatAdmin", customer != null,
                "adminUnreadCount", shoppingChatbotInteractionService.adminUnreadCount(
                        customer,
                        ShoppingClientContext.resolveOrCreateClientKey(request)));
    }

    @GetMapping("/mua-hang/chatbot/admin/lich-su")
    public ChatHistoryResponse adminHistory(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request) {
        return shoppingChatbotInteractionService.adminHistory(
                findCustomer(userDetails),
                ShoppingClientContext.resolveOrCreateClientKey(request));
    }

    @GetMapping("/mua-hang/chatbot/admin/gui")
    public ChatbotRecommendationResponse sendToAdmin(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "message", required = false) String message,
            HttpServletRequest request) {
        if (!StringUtils.hasText(message)) {
            return new ChatbotRecommendationResponse("Bạn nhập nội dung cần hỗ trợ trước nhé.", java.util.List.of());
        }
        return shoppingChatbotInteractionService.sendCustomerMessageToAdmin(
                findCustomer(userDetails),
                ShoppingClientContext.resolveOrCreateClientKey(request),
                message);
    }

    private NguoiDung findCustomer(SneakerUserDetails userDetails) {
        if (userDetails == null || !"KHACH_HANG".equals(userDetails.getRoleCode())) {
            return null;
        }
        return nguoiDungRepository.findById(userDetails.getId()).orElse(null);
    }
}
