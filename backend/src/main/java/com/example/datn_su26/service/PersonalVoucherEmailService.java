package com.example.datn_su26.service;

import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PersonalVoucherEmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonalVoucherEmailService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean enabled;
    private final String senderEmail;

    public PersonalVoucherEmailService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.order-status-email.enabled:false}") boolean enabled,
            @Value("${spring.mail.username:}") String senderEmail) {
        this.mailSenderProvider = mailSenderProvider;
        this.enabled = enabled;
        this.senderEmail = senderEmail;
    }

    public int sendPersonalVoucher(MaGiamGia voucher, Collection<NguoiDung> customers) {
        if (!enabled || voucher == null || customers == null || customers.isEmpty()) {
            return 0;
        }
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            LOGGER.warn("Chưa cấu hình SMTP; không gửi email mã cá nhân {}.", voucher.getMaCode());
            return 0;
        }
        int sentCount = 0;
        for (NguoiDung customer : customers) {
            String recipient = customer == null ? null : StringUtils.trimWhitespace(customer.getEmail());
            if (!StringUtils.hasText(recipient)) {
                continue;
            }
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
                if (StringUtils.hasText(senderEmail)) {
                    helper.setFrom(senderEmail);
                }
                helper.setTo(recipient);
                helper.setSubject("Gold Goose | Bạn nhận được mã giảm giá " + voucher.getMaCode());
                helper.setText(buildHtmlMessage(voucher, customer), true);
                mailSender.send(message);
                sentCount++;
            } catch (RuntimeException | jakarta.mail.MessagingException exception) {
                LOGGER.warn("Không gửi được email mã cá nhân {} tới {}: {}",
                        voucher.getMaCode(), recipient, exception.getMessage());
            }
        }
        return sentCount;
    }

    private String buildHtmlMessage(MaGiamGia voucher, NguoiDung customer) {
        String customerName = StringUtils.hasText(customer.getHoTen()) ? customer.getHoTen() : "Quý khách";
        String discount = escapeHtml(voucher.getMoTaGiamGia());
        String start = voucher.getNgayBatDau() == null ? "Ngay" : voucher.getNgayBatDau().format(DATE_FORMAT);
        String end = voucher.getNgayKetThuc() == null ? "Không giới hạn" : voucher.getNgayKetThuc().format(DATE_FORMAT);
        return "<div style=\"max-width:520px;margin:24px auto;border:4px solid #18b7c7;padding:24px;font-family:Arial,sans-serif;color:#222;\">"
                + "<h2 style=\"margin:0 0 18px;color:#d6191f;\">Gold Goose</h2>"
                + "<p>Xin chào <strong>" + escapeHtml(customerName) + "</strong>,</p>"
                + "<p>Gold Goose tặng riêng bạn phiếu giảm giá này.</p>"
                + "<div style=\"margin:20px 0;border:8px solid #ff562f;text-align:center;\">"
                + "<div style=\"padding:10px;background:#ff562f;color:#fff;font-weight:bold;\">HÃY NHẬP MÃ</div>"
                + "<div style=\"padding:14px;color:#ff562f;font-size:24px;font-weight:bold;\">" + escapeHtml(voucher.getMaCode()) + "</div></div>"
                + "<p style=\"text-align:center;font-size:19px;\">Để nhận ngay phiếu giảm giá: <strong style=\"color:#d6191f;\">" + discount + "</strong></p>"
                + "<p style=\"text-align:center;font-size:12px;color:#666;\">Ngày bắt đầu: " + escapeHtml(start)
                + "<br>Ngày kết thúc: " + escapeHtml(end) + "</p>"
                + "</div>";
    }

    private String escapeHtml(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
