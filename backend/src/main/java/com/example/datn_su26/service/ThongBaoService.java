package com.example.datn_su26.service;

import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.ChatMessage;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.ThongBao;
import com.example.datn_su26.repository.ChatConversationRepository;
import com.example.datn_su26.repository.ThongBaoRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ThongBaoService {

    private final ThongBaoRepository thongBaoRepository;
    private final ChatConversationRepository chatConversationRepository;
    private final ChatConversationService chatConversationService;

    public ThongBaoService(
            ThongBaoRepository thongBaoRepository,
            ChatConversationRepository chatConversationRepository,
            ChatConversationService chatConversationService) {
        this.thongBaoRepository = thongBaoRepository;
        this.chatConversationRepository = chatConversationRepository;
        this.chatConversationService = chatConversationService;
    }

    @Transactional
    public void notifyAdmins(String title, String content, String url) {
        ThongBao notification = new ThongBao();
        notification.setDoiTuongNhan(ThongBao.ADMIN);
        notification.setLoaiThongBao(ThongBao.ORDER);
        notification.setTieuDe(title);
        notification.setNoiDung(content);
        notification.setUrl(url);
        thongBaoRepository.save(notification);
    }

    @Transactional
    public void notifyCustomer(HoaDon hoaDon, String title, String content) {
        if (hoaDon == null) {
            return;
        }
        if (hoaDon.getNguoiDung() == null && !StringUtils.hasText(hoaDon.getClientKeyKhachLe())) {
            return;
        }
        ThongBao notification = new ThongBao();
        notification.setDoiTuongNhan(ThongBao.CUSTOMER);
        notification.setNguoiDung(hoaDon.getNguoiDung());
        notification.setClientKey(hoaDon.getClientKeyKhachLe());
        notification.setLoaiThongBao(ThongBao.ORDER);
        notification.setTieuDe(title);
        notification.setNoiDung(content);
        notification.setUrl("/khach-hang/don-hang/" + hoaDon.getId());
        thongBaoRepository.save(notification);
    }

    @Transactional
    public void notifyCustomer(NguoiDung customer, String title, String content, String url) {
        notifyCustomer(customer, title, content, url, ThongBao.ORDER);
    }

    @Transactional
    public void notifyCustomerPromotion(NguoiDung customer, String title, String content, String url) {
        notifyCustomer(customer, title, content, url, ThongBao.PROMOTION);
    }

    private void notifyCustomer(NguoiDung customer, String title, String content, String url, String type) {
        if (customer == null) {
            return;
        }
        ThongBao notification = new ThongBao();
        notification.setDoiTuongNhan(ThongBao.CUSTOMER);
        notification.setNguoiDung(customer);
        notification.setLoaiThongBao(type);
        notification.setTieuDe(title);
        notification.setNoiDung(content);
        notification.setUrl(url);
        thongBaoRepository.save(notification);
    }

    public List<Map<String, Object>> adminNotifications() {
        List<Map<String, Object>> notifications = new ArrayList<>();
        chatConversationRepository.findAllByLoaiCuocChatAndNguoiDungIsNotNullOrderByNgayCapNhatDescIdDesc(
                        ChatConversation.ADMIN)
                .forEach(conversation -> {
                    long unreadCount = chatConversationService.unreadCount(conversation, ChatMessage.ADMIN);
                    if (unreadCount > 0) {
                        Map<String, Object> chatNotification = new LinkedHashMap<>();
                        chatNotification.put("id", "");
                        chatNotification.put("type", "CHAT");
                        chatNotification.put("title", conversation.getNguoiDung() != null
                                ? conversation.getNguoiDung().getHoTen()
                                : "Khách hàng");
                        chatNotification.put("content", unreadCount + " tin nhắn chưa đọc");
                        chatNotification.put("url", "/admin/chat?conversationId=" + conversation.getId());
                        chatNotification.put("unread", true);
                        chatNotification.put("createdAt", conversation.getNgayCapNhat());
                        notifications.add(chatNotification);
                    }
                });
        thongBaoRepository.findTop20ByDoiTuongNhanOrderByNgayTaoDesc(ThongBao.ADMIN)
                .forEach(notification -> notifications.add(toView(notification)));
        return notifications;
    }

    public List<Map<String, Object>> customerNotifications(NguoiDung customer, String clientKey) {
        List<Map<String, Object>> notifications = new ArrayList<>();
        List<ThongBao> orderNotifications = customer != null
                ? thongBaoRepository.findTop20ByDoiTuongNhanAndNguoiDungOrderByNgayTaoDesc(ThongBao.CUSTOMER, customer)
                : (StringUtils.hasText(clientKey)
                        ? thongBaoRepository.findTop20ByDoiTuongNhanAndClientKeyOrderByNgayTaoDesc(ThongBao.CUSTOMER, clientKey)
                        : List.of());
        orderNotifications.forEach(notification -> notifications.add(toView(notification)));
        return notifications;
    }

    public long unreadCount(List<Map<String, Object>> notifications) {
        return notifications.stream()
                .filter(notification -> Boolean.TRUE.equals(notification.get("unread")))
                .count();
    }

    @Transactional
    public void markRead(Integer id) {
        if (id == null) {
            return;
        }
        thongBaoRepository.findById(id).ifPresent(notification -> {
            notification.setDaDoc(true);
            thongBaoRepository.save(notification);
        });
    }

    private Map<String, Object> toView(ThongBao notification) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", notification.getId());
        view.put("type", notification.getLoaiThongBao());
        view.put("title", notification.getTieuDe());
        view.put("content", notification.getNoiDung());
        view.put("url", notification.getUrl() == null ? "" : notification.getUrl());
        view.put("unread", !Boolean.TRUE.equals(notification.getDaDoc()));
        view.put("createdAt", notification.getNgayTao());
        return view;
    }
}
