package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.service.OrderStatusEmailService;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class OrderStatusEmailServiceTests {

    @Mock
    private ObjectProvider<JavaMailSender> mailSenderProvider;

    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendsEmailForUpdatedOnlineOrder() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        OrderStatusEmailService service = new OrderStatusEmailService(
                mailSenderProvider, true, "shop@goldengoose.test");
        HoaDon hoaDon = onlineOrder();

        service.sendStatusUpdate(hoaDon);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();
        assertThat(message.getTo()).containsExactly("customer@example.com");
        assertThat(message.getSubject()).contains("#42");
        assertThat(message.getText()).contains("Đang giao").contains("GGD00000042");
    }

    @Test
    void sendsOrderConfirmationEmailForOnlineOrder() throws Exception {
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        OrderStatusEmailService service = new OrderStatusEmailService(
                mailSenderProvider, true, "shop@goldengoose.test");
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        service.sendOrderCreated(onlineOrder(), discountedOrderItems());

        ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        MimeMessage message = messageCaptor.getValue();
        assertThat(message.getSubject()).contains("Đặt hàng thành công").contains("#42");
        assertThat(message.getContent().toString())
                .contains("Size 42 / Trắng / Cổ thấp")
                .contains("Giảm 500.000 đ (14%)")
                .contains("Tổng tiền sản phẩm")
                .contains("Số điện thoại: <strong>0987654321</strong>")
                .contains("Địa chỉ giao hàng: <strong>30 Thuốc Bắc</strong>");
    }

    @Test
    void doesNotSendForCounterOrder() {
        OrderStatusEmailService service = new OrderStatusEmailService(
                mailSenderProvider, true, "shop@goldengoose.test");
        HoaDon hoaDon = new HoaDon();
        hoaDon.setId(42);
        hoaDon.setTrangThaiDon("DA_XAC_NHAN");

        service.sendStatusUpdate(hoaDon);

        verify(mailSenderProvider, never()).getIfAvailable();
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendsReceiptForCompletedCounterOrder() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        OrderStatusEmailService service = new OrderStatusEmailService(
                mailSenderProvider, true, "shop@goldengoose.test");
        HoaDon hoaDon = counterOrder();

        service.sendCounterOrderCompleted(hoaDon);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();
        assertThat(message.getTo()).containsExactly("customer@example.com");
        assertThat(message.getSubject()).contains("Thanh toán thành công").contains("#42");
        assertThat(message.getText()).contains("thanh toán thành công hóa đơn tại quầy");
    }

    @Test
    void sendsStatusUpdateToDeliveryEmailEnteredAtCounter() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        OrderStatusEmailService service = new OrderStatusEmailService(
                mailSenderProvider, true, "shop@goldgoose.test");
        HoaDon hoaDon = counterOrder();
        hoaDon.setEmailKhachLe("nguoi-nhan@example.com");
        hoaDon.setMaVanDon("GGD00000042");
        hoaDon.setTrangThaiDon("DANG_GIAO");

        service.sendStatusUpdate(hoaDon);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();
        assertThat(message.getTo()).containsExactly("nguoi-nhan@example.com");
        assertThat(message.getSubject()).contains("Cập nhật đơn hàng").contains("#42");
        assertThat(message.getText()).contains("Đang giao").contains("GGD00000042");
    }

    private HoaDon onlineOrder() {
        NguoiDung customer = new NguoiDung();
        customer.setHoTen("Nguyễn Minh Đức");
        customer.setEmail("customer@example.com");

        HoaDon hoaDon = new HoaDon();
        hoaDon.setId(42);
        hoaDon.setNguoiDung(customer);
        hoaDon.setDiaChiGiaoHang("30 Thuốc Bắc");
        hoaDon.setSdtNguoiNhan("0987654321");
        hoaDon.setMaVanDon("GGD00000042");
        hoaDon.setTrangThaiDon("DANG_GIAO");
        return hoaDon;
    }

    private HoaDon counterOrder() {
        NguoiDung customer = new NguoiDung();
        customer.setHoTen("Nguyễn Minh Đức");
        customer.setEmail("customer@example.com");

        HoaDon hoaDon = new HoaDon();
        hoaDon.setId(42);
        hoaDon.setNguoiDung(customer);
        hoaDon.setTongTien(new java.math.BigDecimal("3500000"));
        hoaDon.setTrangThaiDon("HOAN_THANH");
        return hoaDon;
    }

    private List<HoaDonChiTiet> discountedOrderItems() {
        SanPham product = new SanPham();
        product.setTenSanPham("Giày Gold Goose Test");
        KichThuoc size = new KichThuoc();
        size.setTenKichThuoc("42");
        MauSac color = new MauSac();
        color.setTenMau("Trắng");
        KieuDang collar = new KieuDang();
        collar.setTenKieuDang("thấp");
        SanPhamChiTiet variant = new SanPhamChiTiet();
        variant.setSanPham(product);
        variant.setKichThuoc(size);
        variant.setMauSac(color);
        variant.setKieuDang(collar);
        variant.setGiaBan(new BigDecimal("3500000"));

        HoaDonChiTiet item = new HoaDonChiTiet();
        item.setSanPhamChiTiet(variant);
        item.setGia(new BigDecimal("3000000"));
        item.setSoLuong(3);
        return List.of(item);
    }
}
