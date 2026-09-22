package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.datn_su26.dto.ShippingCalculationRequest;
import com.example.datn_su26.dto.ShippingCalculationResponse;
import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.Xa;
import com.example.datn_su26.repository.HuyenRepository;
import com.example.datn_su26.repository.TinhRepository;
import com.example.datn_su26.repository.XaRepository;
import com.example.datn_su26.service.GhnShippingGateway;
import com.example.datn_su26.service.ShippingCalculationService;
import com.example.datn_su26.service.ShippingFeeService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ShippingCalculationServiceTests {

    @Test
    void fallsBackToRegionalFeeWhenGhnCannotQuoteAddress() {
        Tinh province = new Tinh();
        province.setId(1);
        province.setTenTinh("Gia Lai");
        province.setTrangThai(true);

        Huyen district = new Huyen();
        district.setId(2);
        district.setTinh(province);
        district.setTenHuyen("Thị xã Hoài Nhơn");
        district.setTrangThai(true);

        Xa ward = new Xa();
        ward.setId(3);
        ward.setHuyen(district);
        ward.setTenXa("Phường Hoài Nhơn Nam");
        ward.setTrangThai(true);

        TinhRepository tinhRepository = mock(TinhRepository.class);
        HuyenRepository huyenRepository = mock(HuyenRepository.class);
        XaRepository xaRepository = mock(XaRepository.class);
        GhnShippingGateway ghnShippingGateway = mock(GhnShippingGateway.class);
        when(tinhRepository.findById(1)).thenReturn(Optional.of(province));
        when(huyenRepository.findById(2)).thenReturn(Optional.of(district));
        when(xaRepository.findById(3)).thenReturn(Optional.of(ward));
        when(ghnShippingGateway.isConfigured()).thenReturn(true);
        when(ghnShippingGateway.calculate(any(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("Không tìm thấy phường/xã tương ứng trên GHN."));

        ShippingCalculationService service = new ShippingCalculationService(
                tinhRepository,
                huyenRepository,
                xaRepository,
                ghnShippingGateway,
                new ShippingFeeService());

        ShippingCalculationResponse quote = service.calculate(new ShippingCalculationRequest(
                1, 2, 3, BigDecimal.valueOf(500_000), BigDecimal.ONE, "TIEU_CHUAN"));

        assertThat(quote.finalShippingFee()).isEqualByComparingTo(BigDecimal.valueOf(30_000));
        assertThat(quote.estimatedDeliveryFrom()).isNotNull();
        assertThat(quote.estimatedDeliveryTo()).isNotNull();
        assertThat(quote.message()).contains("tạm tính theo khu vực");
    }
}
