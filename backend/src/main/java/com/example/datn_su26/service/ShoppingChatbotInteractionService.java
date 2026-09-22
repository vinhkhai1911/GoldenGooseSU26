package com.example.datn_su26.service;

import com.example.datn_su26.dto.ChatHistoryResponse;
import com.example.datn_su26.dto.ChatbotRecommendationResponse;
import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.ChatMessage;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ShoppingChatbotInteractionService {

    private static final String ACTIVE_CART = "DANG_SU_DUNG";

    private final ProductRecommendationChatbotService productRecommendationChatbotService;
    private final ChatConversationService chatConversationService;
    private final GioHangRepository gioHangRepository;
    private final GioHangChiTietRepository gioHangChiTietRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;

    public ShoppingChatbotInteractionService(
            ProductRecommendationChatbotService productRecommendationChatbotService,
            ChatConversationService chatConversationService,
            GioHangRepository gioHangRepository,
            GioHangChiTietRepository gioHangChiTietRepository,
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository) {
        this.productRecommendationChatbotService = productRecommendationChatbotService;
        this.chatConversationService = chatConversationService;
        this.gioHangRepository = gioHangRepository;
        this.gioHangChiTietRepository = gioHangChiTietRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
    }

    @Transactional
    public ChatbotRecommendationResponse handleBotMessage(NguoiDung customer, String clientKey, String message) {
        ChatConversation conversation = chatConversationService.getOrCreateConversation(
                customer,
                clientKey,
                ChatConversation.BOT);
        if (StringUtils.hasText(message)) {
            chatConversationService.append(conversation, ChatMessage.CUSTOMER, message);
        }

        ChatbotRecommendationResponse response = buildBotResponse(customer, clientKey, message);
        chatConversationService.append(conversation, ChatMessage.BOT, response.message());
        ChatHistoryResponse history = chatConversationService.history(conversation, ChatMessage.CUSTOMER);
        return new ChatbotRecommendationResponse(response.message(), response.suggestions(), history.messages());
    }

    public ChatHistoryResponse history(NguoiDung customer, String clientKey) {
        return chatConversationService.history(chatConversationService.getOrCreateConversation(
                customer,
                clientKey,
                ChatConversation.BOT), ChatMessage.CUSTOMER);
    }

    public ChatHistoryResponse adminHistory(NguoiDung customer, String clientKey) {
        if (customer == null) {
            return new ChatHistoryResponse(null, List.of());
        }
        return chatConversationService.history(chatConversationService.findConversation(
                customer,
                clientKey,
                ChatConversation.ADMIN).orElse(null), ChatMessage.CUSTOMER);
    }

    public long adminUnreadCount(NguoiDung customer, String clientKey) {
        if (customer == null) {
            return 0;
        }
        return chatConversationService.unreadCount(chatConversationService.findConversation(
                        customer,
                        clientKey,
                        ChatConversation.ADMIN)
                .orElse(null), ChatMessage.CUSTOMER);
    }

    @Transactional
    public ChatbotRecommendationResponse sendCustomerMessageToAdmin(NguoiDung customer, String clientKey, String message) {
        if (customer == null) {
            return new ChatbotRecommendationResponse(
                    "Khách vãng lai chỉ dùng được chatbot AI. Bạn đăng nhập tài khoản khách hàng để nhắn admin nhé.",
                    List.of());
        }
        ChatConversation conversation = chatConversationService.getOrCreateConversation(
                customer,
                clientKey,
                ChatConversation.ADMIN);
        conversation = chatConversationService.assignToAvailableAgent(conversation);
        chatConversationService.append(conversation, ChatMessage.CUSTOMER, message);
        return new ChatbotRecommendationResponse(
                "Mình đã gửi tin nhắn cho admin. Shop sẽ phản hồi ngay trong khung chat này.",
                List.of(),
                chatConversationService.history(conversation, ChatMessage.CUSTOMER).messages());
    }

    private ChatbotRecommendationResponse buildBotResponse(NguoiDung customer, String clientKey, String message) {
        String normalizedMessage = normalize(message);
        if (isCartQuestion(normalizedMessage)) {
            return new ChatbotRecommendationResponse(cartAnswer(customer, clientKey), List.of());
        }
        if (isOrderQuestion(normalizedMessage)) {
            return new ChatbotRecommendationResponse(orderAnswer(customer, clientKey), List.of());
        }
        return productRecommendationChatbotService.recommend(message);
    }

    private String cartAnswer(NguoiDung customer, String clientKey) {
        GioHang cart = customer != null
                ? gioHangRepository.findFirstByNguoiDungAndTrangThaiIgnoreCase(customer, ACTIVE_CART).orElse(null)
                : gioHangRepository.findFirstByClientKeyAndTrangThaiIgnoreCase(clientKey, ACTIVE_CART).orElse(null);
        if (cart == null) {
            return "Giỏ hàng của bạn hiện chưa có sản phẩm nào.";
        }
        List<GioHangChiTiet> items = gioHangChiTietRepository.findByGioHangOrderByIdDesc(cart);
        if (items.isEmpty()) {
            return "Giỏ hàng của bạn hiện chưa có sản phẩm nào.";
        }
        int totalQuantity = items.stream()
                .map(GioHangChiTiet::getSoLuong)
                .filter(quantity -> quantity != null && quantity > 0)
                .reduce(0, Integer::sum);
        BigDecimal total = items.stream()
                .map(GioHangChiTiet::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String firstProduct = productName(items.get(0).getSanPhamChiTiet());
        return "Giỏ hàng của bạn có " + totalQuantity + " sản phẩm, tạm tính "
                + formatMoney(total) + ". Mẫu mới nhất trong giỏ: " + firstProduct + ".";
    }

    private String orderAnswer(NguoiDung customer, String clientKey) {
        List<HoaDon> orders = customer != null
                ? hoaDonRepository.findByNguoiDungOrderByIdDesc(customer)
                : hoaDonRepository.findByClientKeyKhachLeOrderByIdDesc(clientKey);
        if (orders.isEmpty()) {
            return "Bạn hiện chưa có đơn hàng nào.";
        }
        HoaDon latestOrder = orders.get(0);
        List<HoaDonChiTiet> details = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(latestOrder);
        String productSummary = details.isEmpty()
                ? "chưa có chi tiết sản phẩm"
                : productName(details.get(0).getSanPhamChiTiet());
        return "Đơn gần nhất của bạn là #" + latestOrder.getId()
                + " - " + latestOrder.getTrangThaiHienThi()
                + ", tổng thanh toán " + formatMoney(latestOrder.getTongTien())
                + ". Sản phẩm: " + productSummary + ".";
    }

    private boolean isCartQuestion(String normalizedMessage) {
        return normalizedMessage.contains("gio hang")
                || normalizedMessage.contains("cart")
                || normalizedMessage.contains("trong gio");
    }

    private boolean isOrderQuestion(String normalizedMessage) {
        return normalizedMessage.contains("don hang")
                || normalizedMessage.contains("hoa don")
                || normalizedMessage.contains("trang thai")
                || normalizedMessage.contains("dang giao")
                || normalizedMessage.contains("giao hang");
    }

    private String productName(SanPhamChiTiet variant) {
        SanPham product = variant == null ? null : variant.getSanPham();
        return product == null || !StringUtils.hasText(product.getTenSanPham())
                ? "Sản phẩm"
                : product.getTenSanPham();
    }

    private String formatMoney(BigDecimal value) {
        BigDecimal safeValue = value == null ? BigDecimal.ZERO : value;
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", safeValue);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
