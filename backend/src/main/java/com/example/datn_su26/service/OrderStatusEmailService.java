package com.example.datn_su26.service;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.YeuCauTraHang;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OrderStatusEmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderStatusEmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean enabled;
    private final String senderEmail;

    public OrderStatusEmailService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.order-status-email.enabled:false}") boolean enabled,
            @Value("${spring.mail.username:}") String senderEmail) {
        this.mailSenderProvider = mailSenderProvider;
        this.enabled = enabled;
        this.senderEmail = senderEmail;
    }

    /**
     * Gửi email cho khách của đơn online. Mọi lỗi SMTP chỉ được ghi log để việc
     * cập nhật trạng thái đơn không bị gián đoạn.
     */
    public void sendStatusUpdate(HoaDon hoaDon) {
        sendEmail(
                hoaDon,
                "Gold Goose | Cập nhật đơn hàng #",
                buildStatusMessage(hoaDon),
                "cập nhật trạng thái");
    }

    public void sendOrderCreated(HoaDon hoaDon, List<HoaDonChiTiet> orderItems) {
        if (!enabled || hoaDon == null) {
            return;
        }

        String recipient = StringUtils.trimWhitespace(hoaDon.getEmailNguoiNhanHienThi());
        if (!StringUtils.hasText(recipient)) {
            LOGGER.warn("Không thể gửi email đặt hàng: đơn #{} không có email khách.", hoaDon.getId());
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            LOGGER.warn("Chưa có cấu hình SMTP; không gửi email đặt hàng cho đơn #{}.", hoaDon.getId());
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            if (StringUtils.hasText(senderEmail)) {
                helper.setFrom(senderEmail);
            }
            helper.setTo(recipient);
            helper.setSubject("Gold Goose | Đặt hàng thành công #" + hoaDon.getId());
            helper.setText(buildOrderCreatedMessage(hoaDon, orderItems), true);
            mailSender.send(message);
            LOGGER.info("Đã gửi email đặt hàng thành công cho đơn #{} tới {}.", hoaDon.getId(), recipient);
        } catch (MessagingException | RuntimeException exception) {
            LOGGER.warn("Không gửi được email đặt hàng thành công cho đơn #{}: {}", hoaDon.getId(), exception.getMessage());
        }
    }

    public void sendCounterOrderCompleted(HoaDon hoaDon) {
        sendEmail(
                hoaDon,
                "Gold Goose | Thanh toán thành công #",
                buildCounterOrderCompletedMessage(hoaDon),
                "thanh toán tại quầy thành công");
    }

    /** Gửi email khi nhân viên hoặc quản trị viên cập nhật yêu cầu trả hàng. */
    public void sendReturnStatusUpdate(YeuCauTraHang returnRequest) {
        if (returnRequest == null || returnRequest.getHoaDon() == null) {
            return;
        }
        HoaDon hoaDon = returnRequest.getHoaDon();
        String customerName = StringUtils.hasText(hoaDon.getTenNguoiNhanHienThi())
                ? hoaDon.getTenNguoiNhanHienThi()
                : "Quý khách";
        String content = "Xin chào " + customerName + ",\n\n"
                + "Yêu cầu trả hàng " + returnRequest.getMaYeuCau()
                + " của đơn hàng #" + hoaDon.getId() + " vừa được cập nhật.\n"
                + "Trạng thái mới: " + returnRequest.getTrangThaiHienThi() + ".\n"
                + (StringUtils.hasText(returnRequest.getLyDoTuChoi())
                        ? "Lý do từ chối: " + returnRequest.getLyDoTuChoi() + ".\n"
                        : "")
                + "\nBạn có thể xem chi tiết trong mục Đơn hàng trên Gold Goose.\n\n"
                + "Gold Goose";
        sendEmail(
                hoaDon,
                "Gold Goose | Cập nhật yêu cầu trả hàng #",
                content,
                "cập nhật yêu cầu trả hàng");
    }

    private void sendEmail(HoaDon hoaDon, String subjectPrefix, String content, String emailType) {
        if (!enabled || hoaDon == null) {
            return;
        }

        String recipient = StringUtils.trimWhitespace(hoaDon.getEmailNguoiNhanHienThi());
        if (!StringUtils.hasText(recipient)) {
            LOGGER.warn("Không thể gửi email cập nhật trạng thái: đơn #{} không có email khách.", hoaDon.getId());
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            LOGGER.warn("Chưa có cấu hình SMTP; không gửi email trạng thái cho đơn #{}.", hoaDon.getId());
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        if (StringUtils.hasText(senderEmail)) {
            message.setFrom(senderEmail);
        }
        message.setTo(recipient);
        message.setSubject(subjectPrefix + hoaDon.getId());
        message.setText(content);

        try {
            mailSender.send(message);
            LOGGER.info("Đã gửi email {} cho đơn #{} tới {}.", emailType, hoaDon.getId(), recipient);
        } catch (RuntimeException exception) {
            LOGGER.warn("Không gửi được email {} cho đơn #{}: {}", emailType, hoaDon.getId(), exception.getMessage());
        }
    }

    private String buildStatusMessage(HoaDon hoaDon) {
        String customerName = StringUtils.hasText(hoaDon.getTenNguoiNhanHienThi())
                ? hoaDon.getTenNguoiNhanHienThi()
                : "Quý khách";
        String trackingCode = StringUtils.hasText(hoaDon.getMaVanDon())
                ? "\nMã vận đơn: " + hoaDon.getMaVanDon()
                : "";
        return "Xin chào " + customerName + ",\n\n"
                + "Đơn hàng #" + hoaDon.getId() + " của bạn vừa được cập nhật.\n"
                + "Trạng thái mới: " + hoaDon.getTrangThaiHienThi() + "."
                + trackingCode
                + "\n\nBạn có thể xem chi tiết đơn hàng trong mục Đơn hàng trên Gold Goose.\n\n"
                + "Gold Goose";
    }

    private String buildOrderCreatedMessage(HoaDon hoaDon, List<HoaDonChiTiet> orderItems) {
        String customerName = StringUtils.hasText(hoaDon.getTenNguoiNhanHienThi())
                ? hoaDon.getTenNguoiNhanHienThi()
                : "Quý khách";
        List<HoaDonChiTiet> items = orderItems == null ? Collections.emptyList() : orderItems;
        int totalQuantity = items.stream()
                .map(HoaDonChiTiet::getSoLuong)
                .filter(quantity -> quantity != null && quantity > 0)
                .mapToInt(Integer::intValue)
                .sum();
        boolean showLineTotal = totalQuantity > 2;

        StringBuilder rows = new StringBuilder();
        for (HoaDonChiTiet item : items) {
            rows.append("<tr>")
                    .append("<td style=\"padding:10px;border-bottom:1px solid #e9e2f4;\">")
                    .append(escapeHtml(productName(item))).append("</td>")
                    .append("<td style=\"padding:10px;border-bottom:1px solid #e9e2f4;\">")
                    .append(escapeHtml(variantLabel(item))).append("</td>")
                    .append("<td style=\"padding:10px;border-bottom:1px solid #e9e2f4;text-align:center;\">")
                    .append(item.getSoLuong() == null ? 0 : item.getSoLuong()).append("</td>")
                    .append("<td style=\"padding:10px;border-bottom:1px solid #e9e2f4;text-align:right;\">")
                    .append(priceLabel(item));
            if (showLineTotal) {
                rows.append("</td><td style=\"padding:10px;border-bottom:1px solid #e9e2f4;text-align:right;font-weight:700;\">")
                        .append(formatCurrency(item.getThanhTien()));
            }
            rows.append("</td></tr>");
        }
        if (items.isEmpty()) {
            rows.append("<tr><td colspan=\"").append(showLineTotal ? 5 : 4)
                    .append("\" style=\"padding:10px;\">Chi tiết sản phẩm đang được cập nhật.</td></tr>");
        }

        String discountSummary = hoaDon.getMaGiamGia() != null
                ? "<p style=\"margin:12px 0 0;color:#5f6287;\">Giảm giá hóa đơn đã áp dụng: <strong>"
                + formatCurrency(invoiceDiscount(hoaDon, items)) + "</strong></p>"
                : "";
        String deliveryInformation = "<div style=\"margin-top:16px;padding:14px;border:1px solid #ded2ef;border-radius:8px;background:#fcfaff;\">"
                + "<strong style=\"color:#4a27b8;\">Thông tin nhận hàng</strong><br>"
                + "Số điện thoại: <strong>" + escapeHtml(valueOrDash(hoaDon.getSdtNguoiNhanHienThi())) + "</strong><br>"
                + "Địa chỉ giao hàng: <strong>" + escapeHtml(valueOrDash(hoaDon.getDiaChiGiaoHangDayDu())) + "</strong>"
                + "</div>";
        return "<div style=\"font-family:Arial,sans-serif;color:#20235a;line-height:1.5;max-width:760px;margin:auto;\">"
                + "<h2 style=\"color:#933db1;\">Gold Goose đã nhận được đơn hàng #" + hoaDon.getId() + "</h2>"
                + "<p>Xin chào " + escapeHtml(customerName) + ",</p>"
                + "<p>Cảm ơn bạn đã đặt hàng. Dưới đây là chi tiết đơn hàng của bạn:</p>"
                + "<table style=\"width:100%;border-collapse:collapse;border:1px solid #ded2ef;font-size:14px;\">"
                + "<thead><tr style=\"background:#f5effb;color:#4a27b8;\">"
                + "<th style=\"padding:10px;text-align:left;\">Sản phẩm</th>"
                + "<th style=\"padding:10px;text-align:left;\">Size / Màu sắc / Cổ</th>"
                + "<th style=\"padding:10px;text-align:center;\">Số lượng</th>"
                + "<th style=\"padding:10px;text-align:right;\">Giá</th>"
                + (showLineTotal ? "<th style=\"padding:10px;text-align:right;\">Tổng tiền sản phẩm</th>" : "")
                + "</tr></thead><tbody>" + rows + "</tbody></table>"
                + discountSummary
                + "<p style=\"margin:14px 0 0;\">Tổng thanh toán: <strong style=\"color:#933db1;font-size:18px;\">"
                + formatCurrency(hoaDon.getTongTien()) + "</strong></p>"
                + deliveryInformation
                + "<p>Mã vận đơn: <strong>" + escapeHtml(valueOrDash(hoaDon.getMaVanDon())) + "</strong><br>"
                + "Trạng thái hiện tại: <strong>" + escapeHtml(hoaDon.getTrangThaiHienThi()) + "</strong></p>"
                + "<p>Chúng tôi sẽ gửi email tiếp theo khi trạng thái đơn hàng được cập nhật.</p>"
                + "<p>Gold Goose</p></div>";
    }

    private String productName(HoaDonChiTiet item) {
        SanPhamChiTiet variant = item == null ? null : item.getSanPhamChiTiet();
        return variant != null && variant.getSanPham() != null && StringUtils.hasText(variant.getSanPham().getTenSanPham())
                ? variant.getSanPham().getTenSanPham() : "Sản phẩm";
    }

    private String variantLabel(HoaDonChiTiet item) {
        SanPhamChiTiet variant = item == null ? null : item.getSanPhamChiTiet();
        String size = variant != null && variant.getKichThuoc() != null ? variant.getKichThuoc().getTenKichThuoc() : "-";
        String color = variant != null && variant.getMauSac() != null ? variant.getMauSac().getTenMau() : "-";
        String collar = variant != null && variant.getKieuDang() != null ? variant.getKieuDang().getTenKieuDang() : "-";
        return "Size " + valueOrDash(size) + " / " + valueOrDash(color) + " / Cổ " + valueOrDash(collar);
    }

    private String priceLabel(HoaDonChiTiet item) {
        BigDecimal salePrice = item == null || item.getGia() == null ? BigDecimal.ZERO : item.getGia();
        SanPhamChiTiet variant = item == null ? null : item.getSanPhamChiTiet();
        BigDecimal originalPrice = variant == null ? null : variant.getGiaBan();
        if (originalPrice == null || originalPrice.compareTo(salePrice) <= 0) {
            return formatCurrency(salePrice);
        }
        BigDecimal discount = originalPrice.subtract(salePrice);
        BigDecimal percent = discount.multiply(BigDecimal.valueOf(100))
                .divide(originalPrice, 0, RoundingMode.HALF_UP);
        return "<strong>" + formatCurrency(salePrice) + "</strong><br>"
                + "<span style=\"color:#7c7193;text-decoration:line-through;\">" + formatCurrency(originalPrice) + "</span><br>"
                + "<span style=\"color:#0d8b4c;\">Giảm " + formatCurrency(discount) + " (" + percent + "%)</span>";
    }

    private BigDecimal invoiceDiscount(HoaDon hoaDon, List<HoaDonChiTiet> items) {
        BigDecimal lineTotal = items.stream().map(HoaDonChiTiet::getThanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal shippingFee = hoaDon.getPhiVanChuyen() == null ? BigDecimal.ZERO : hoaDon.getPhiVanChuyen();
        BigDecimal total = hoaDon.getTongTien() == null ? BigDecimal.ZERO : hoaDon.getTongTien();
        return lineTotal.add(shippingFee).subtract(total).max(BigDecimal.ZERO);
    }

    private String formatCurrency(BigDecimal amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
        formatter.setMaximumFractionDigits(0);
        formatter.setMinimumFractionDigits(0);
        return formatter.format(amount == null ? BigDecimal.ZERO : amount) + " đ";
    }

    private String valueOrDash(String value) {
        return StringUtils.hasText(value) ? value : "-";
    }

    private String escapeHtml(String value) {
        return valueOrDash(value).replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private String buildCounterOrderCompletedMessage(HoaDon hoaDon) {
        String customerName = StringUtils.hasText(hoaDon.getTenNguoiNhanHienThi())
                ? hoaDon.getTenNguoiNhanHienThi()
                : "Quý khách";
        return "Xin chào " + customerName + ",\n\n"
                + "Gold Goose xác nhận bạn đã thanh toán thành công hóa đơn tại quầy #"
                + hoaDon.getId() + ".\n"
                + "Trạng thái hiện tại: " + hoaDon.getTrangThaiHienThi() + ".\n"
                + "Tổng thanh toán: " + hoaDon.getTongTien() + " đ.\n\n"
                + "Cảm ơn bạn đã mua sắm tại Gold Goose.\n\n"
                + "Gold Goose";
    }
}
