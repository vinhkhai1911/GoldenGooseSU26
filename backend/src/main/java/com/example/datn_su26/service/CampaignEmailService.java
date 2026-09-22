package com.example.datn_su26.service;

import com.example.datn_su26.entity.DotGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.NguoiDungRepository;
import java.time.format.DateTimeFormatter;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CampaignEmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CampaignEmailService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final NguoiDungRepository nguoiDungRepository;
    private final ThongBaoService thongBaoService;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean enabled;
    private final String senderEmail;

    public CampaignEmailService(NguoiDungRepository nguoiDungRepository,
            ThongBaoService thongBaoService,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.order-status-email.enabled:false}") boolean enabled,
            @Value("${spring.mail.username:}") String senderEmail) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.thongBaoService = thongBaoService;
        this.mailSenderProvider = mailSenderProvider;
        this.enabled = enabled;
        this.senderEmail = senderEmail;
    }

    /**
     * Gửi thông báo trong hệ thống cho mọi khách đã đăng ký tài khoản đang hoạt động.
     * Email chỉ là kênh bổ sung và không được phép làm mất thông báo trong hệ thống.
     */
    public CampaignDeliveryResult sendCampaignCreated(DotGiamGia campaign) {
        if (campaign == null) return new CampaignDeliveryResult(0, 0);
        List<NguoiDung> customers = nguoiDungRepository.findAll().stream()
                .filter(this::isActiveCustomer)
                .toList();
        for (NguoiDung customer : customers) {
            thongBaoService.notifyCustomerPromotion(customer,
                    "Đợt giảm giá mới: " + campaign.getTenDot(),
                    "Gold Goose vừa có ưu đãi " + campaign.getGiaTriHienThi()
                            + ". Xem sản phẩm áp dụng ngay.",
                    "/mua-hang");
        }

        if (!enabled) return new CampaignDeliveryResult(customers.size(), 0);
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            LOGGER.warn("Chưa cấu hình SMTP; thông báo đợt giảm giá {} chỉ được gửi trong hệ thống.",
                    campaign.getMaDot());
            return new CampaignDeliveryResult(customers.size(), 0);
        }
        int sent = 0;
        for (NguoiDung customer : customers) {
            if (!StringUtils.hasText(customer.getEmail())) continue;
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                if (StringUtils.hasText(senderEmail)) message.setFrom(senderEmail);
                message.setTo(customer.getEmail().trim());
                message.setSubject("Gold Goose | Đợt giảm giá mới: " + campaign.getTenDot());
                message.setText(buildMessage(campaign, customer));
                mailSender.send(message);
                sent++;
            } catch (RuntimeException exception) {
                // Không làm lỗi thao tác tạo đợt giảm giá khi một địa chỉ email gửi thất bại.
                LOGGER.warn("Không gửi được email đợt giảm giá {} tới {}: {}", campaign.getMaDot(),
                        customer.getEmail(), exception.getMessage());
            }
        }
        return new CampaignDeliveryResult(customers.size(), sent);
    }

    private boolean isActiveCustomer(NguoiDung customer) {
        return customer != null && Boolean.TRUE.equals(customer.getTrangThai())
                && customer.getVaiTro() != null && Boolean.TRUE.equals(customer.getVaiTro().getTrangThai())
                && "KHACH_HANG".equals(normalizeRole(customer.getVaiTro().getTenVaiTro()));
    }

    private String normalizeRole(String roleName) {
        if (roleName == null) return "";
        String normalized = Normalizer.normalize(roleName, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String compact = normalized.replace("_", "");
        return "KHACHHANG".equals(compact) || "CUSTOMER".equals(compact)
                ? "KHACH_HANG" : normalized;
    }

    public record CampaignDeliveryResult(int notificationCount, int emailCount) {
    }

    private String buildMessage(DotGiamGia campaign, NguoiDung customer) {
        String name = StringUtils.hasText(customer.getHoTen()) ? customer.getHoTen() : "Quý khách";
        String start = campaign.getNgayBatDau() == null ? "Ngay" : campaign.getNgayBatDau().format(DATE_FORMAT);
        String end = campaign.getNgayKetThuc() == null ? "Không giới hạn" : campaign.getNgayKetThuc().format(DATE_FORMAT);
        return "Xin chào " + name + ",\n\n"
                + "Gold Goose vừa tạo đợt giảm giá mới: " + campaign.getTenDot() + ".\n"
                + "Mã đợt: " + campaign.getMaDot() + ".\n"
                + "Ưu đãi: " + campaign.getGiaTriHienThi() + ".\n"
                + "Thời gian: " + start + " - " + end + ".\n\n"
                + "Hãy đăng nhập Gold Goose để xem các sản phẩm áp dụng.\n\nGold Goose";
    }
}
