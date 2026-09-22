package com.example.datn_su26.service;

import com.example.datn_su26.dto.ShippingCalculationRequest;
import com.example.datn_su26.dto.ShippingCalculationResponse;
import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.Xa;
import com.example.datn_su26.repository.HuyenRepository;
import com.example.datn_su26.repository.TinhRepository;
import com.example.datn_su26.repository.XaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class ShippingCalculationService {

    public static final String STANDARD = "TIEU_CHUAN";
    public static final String EXPRESS = "GIAO_NHANH";
    private final TinhRepository tinhRepository;
    private final HuyenRepository huyenRepository;
    private final XaRepository xaRepository;
    private final GhnShippingGateway ghnShippingGateway;
    private final ShippingFeeService shippingFeeService;

    public ShippingCalculationService(
            TinhRepository tinhRepository,
            HuyenRepository huyenRepository,
            XaRepository xaRepository,
            GhnShippingGateway ghnShippingGateway,
            ShippingFeeService shippingFeeService) {
        this.tinhRepository = tinhRepository;
        this.huyenRepository = huyenRepository;
        this.xaRepository = xaRepository;
        this.ghnShippingGateway = ghnShippingGateway;
        this.shippingFeeService = shippingFeeService;
    }

    public ShippingCalculationResponse calculate(ShippingCalculationRequest request) {
        validateRequest(request);
        Tinh province = tinhRepository.findById(request.provinceId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tỉnh/thành phố."));
        Huyen district = huyenRepository.findById(request.districtId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy quận/huyện."));
        Xa ward = xaRepository.findById(request.wardId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phường/xã."));
        validateAddress(province, district, ward);

        String method = normalizeMethod(request.shippingMethod());
        boolean fallbackExpress = EXPRESS.equalsIgnoreCase(method);
        LocalDate fallbackToday = LocalDate.now();
        if (!ghnShippingGateway.isConfigured()) {
            BigDecimal fallbackFee = shippingFeeService.calculateShippingFee(ward);
            return new ShippingCalculationResponse(
                    fallbackFee,
                    BigDecimal.ZERO,
                    fallbackFee,
                    method,
                    fallbackToday.plusDays(fallbackExpress ? 2 : 3),
                    fallbackToday.plusDays(fallbackExpress ? 4 : 6),
                    "Phí vận chuyển tạm tính theo khu vực.");
        }

        GhnShippingGateway.Quote quote;
        try {
            quote = ghnShippingGateway.calculate(province, district, ward, request.totalWeight(), method);
        } catch (IllegalStateException exception) {
            BigDecimal fallbackFee = shippingFeeService.calculateShippingFee(ward);
            return new ShippingCalculationResponse(
                    fallbackFee,
                    BigDecimal.ZERO,
                    fallbackFee,
                    method,
                    fallbackToday.plusDays(fallbackExpress ? 2 : 3),
                    fallbackToday.plusDays(fallbackExpress ? 4 : 6),
                    "GHN chưa thể báo giá cho địa chỉ này. Phí vận chuyển tạm tính theo khu vực.");
        }
        BigDecimal originalFee = quote.fee();
        BigDecimal discount = BigDecimal.ZERO;

        return new ShippingCalculationResponse(
                originalFee,
                discount,
                originalFee,
                method,
                quote.estimatedFrom(),
                quote.estimatedTo(),
                "Phí vận chuyển được tính từ Giao Hàng Nhanh.");
    }

    private void validateRequest(ShippingCalculationRequest request) {
        if (request == null || request.provinceId() == null || request.districtId() == null || request.wardId() == null
                || request.orderAmount() == null || request.totalWeight() == null || request.shippingMethod() == null
                || request.orderAmount().signum() < 0 || request.totalWeight().signum() < 0) {
            throw new IllegalArgumentException("Thiếu hoặc không hợp lệ dữ liệu tính phí vận chuyển.");
        }
    }

    private void validateAddress(Tinh province, Huyen district, Xa ward) {
        if (!province.isDangHoatDong() || !district.isDangHoatDong() || !ward.isDangHoatDong()
                || district.getTinh() == null || ward.getHuyen() == null
                || !province.getId().equals(district.getTinh().getId())
                || !district.getId().equals(ward.getHuyen().getId())) {
            throw new IllegalArgumentException("Địa chỉ giao hàng không hợp lệ hoặc đã ngừng hoạt động.");
        }
    }

    private String normalizeMethod(String method) {
        if (STANDARD.equalsIgnoreCase(method)) {
            return STANDARD;
        }
        if (EXPRESS.equalsIgnoreCase(method)) {
            return EXPRESS;
        }
        throw new IllegalArgumentException("Phương thức vận chuyển không hợp lệ.");
    }
}
