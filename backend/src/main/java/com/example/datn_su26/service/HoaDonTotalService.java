package com.example.datn_su26.service;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class HoaDonTotalService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final HoaDonRepository hoaDonRepository;

    public HoaDonTotalService(
            HoaDonChiTietRepository hoaDonChiTietRepository,
            HoaDonRepository hoaDonRepository) {
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.hoaDonRepository = hoaDonRepository;
    }

    public void updateInvoiceTotal(HoaDon hoaDon) {
        BigDecimal subtotal = calculateSubtotal(hoaDon);
        BigDecimal discountAmount = calculateDiscountAmount(hoaDon);
        BigDecimal shippingFee = hoaDon.getPhiVanChuyen() == null ? BigDecimal.ZERO : hoaDon.getPhiVanChuyen();
        BigDecimal total = subtotal.subtract(discountAmount).add(shippingFee);
        hoaDon.setTongTien(total.max(BigDecimal.ZERO));
        hoaDonRepository.save(hoaDon);
    }

    public BigDecimal calculateSubtotal(HoaDon hoaDon) {
        return hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon)
                .stream()
                .map(HoaDonChiTiet::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateDiscountAmount(MaGiamGia maGiamGia, BigDecimal subtotal) {
        if (!canApply(maGiamGia, subtotal)) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountAmount;
        if ("PERCENT".equalsIgnoreCase(maGiamGia.getKieuGiamGia())) {
            discountAmount = subtotal.multiply(maGiamGia.getGiaTriGiam())
                    .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
            if (maGiamGia.getGiaTriGiamToiDa() != null
                    && maGiamGia.getGiaTriGiamToiDa().compareTo(BigDecimal.ZERO) > 0) {
                discountAmount = discountAmount.min(maGiamGia.getGiaTriGiamToiDa());
            }
        } else {
            discountAmount = maGiamGia.getGiaTriGiam();
        }

        return discountAmount.min(subtotal).max(BigDecimal.ZERO);
    }

    public BigDecimal calculateDiscountAmount(HoaDon hoaDon) {
        if (hoaDon == null) {
            return BigDecimal.ZERO;
        }
        MaGiamGia discount = hoaDon.getMaGiamGia();
        if (discount != null && !discount.isGiamGiaHoaDon()) {
            return BigDecimal.ZERO;
        }
        Set<Integer> applicableVariantIds = discount == null ? Set.of() : discount.getSanPhamChiTiets().stream()
                .map(sanPhamChiTiet -> sanPhamChiTiet.getId())
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        BigDecimal eligibleSubtotal = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon).stream()
                .filter(item -> applicableVariantIds.isEmpty()
                        || (item.getSanPhamChiTiet() != null
                        && applicableVariantIds.contains(item.getSanPhamChiTiet().getId())))
                .map(HoaDonChiTiet::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return calculateDiscountAmount(discount, eligibleSubtotal);
    }

    private boolean canApply(MaGiamGia maGiamGia, BigDecimal subtotal) {
        if (maGiamGia == null || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (maGiamGia.getGiaTriGiam() == null) {
            return false;
        }

        return maGiamGia.getGiaTriToiThieu() == null
                || subtotal.compareTo(maGiamGia.getGiaTriToiThieu()) >= 0;
    }
}
