package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.datn_su26.entity.DotGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.service.CampaignEmailService;
import com.example.datn_su26.service.ThongBaoService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class CampaignEmailServiceTests {

    @Mock private NguoiDungRepository nguoiDungRepository;
    @Mock private ThongBaoService thongBaoService;
    @Mock private ObjectProvider<JavaMailSender> mailSenderProvider;

    @Test
    void createsInAppPromotionForActiveRegisteredCustomersWithoutSmtp() {
        NguoiDung customerWithVietnameseRole = customer("KHÁCH HÀNG", true);
        NguoiDung inactiveCustomer = customer("KHACH_HANG", false);
        NguoiDung staff = customer("NHÂN VIÊN", true);
        when(nguoiDungRepository.findAll()).thenReturn(List.of(customerWithVietnameseRole, inactiveCustomer, staff));
        CampaignEmailService service = new CampaignEmailService(
                nguoiDungRepository, thongBaoService, mailSenderProvider, false, "");

        CampaignEmailService.CampaignDeliveryResult result = service.sendCampaignCreated(campaign());

        assertThat(result.notificationCount()).isEqualTo(1);
        assertThat(result.emailCount()).isZero();
        verify(thongBaoService).notifyCustomerPromotion(eq(customerWithVietnameseRole),
                contains("Đợt giảm giá mới"), any(String.class), eq("/mua-hang"));
        verify(mailSenderProvider, never()).getIfAvailable();
    }

    private NguoiDung customer(String roleName, boolean active) {
        VaiTro role = new VaiTro();
        role.setTenVaiTro(roleName);
        role.setTrangThai(active);
        NguoiDung customer = new NguoiDung();
        customer.setVaiTro(role);
        customer.setEmail("customer@example.com");
        customer.setTrangThai(active);
        return customer;
    }

    private DotGiamGia campaign() {
        DotGiamGia campaign = new DotGiamGia();
        campaign.setMaDot("DGG-TEST");
        campaign.setTenDot("Sale tháng 9");
        return campaign;
    }
}
