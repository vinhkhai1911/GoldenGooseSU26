package com.example.datn_su26.service;

import com.example.datn_su26.entity.DotGiamGia;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.DotGiamGiaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Tính giá bán theo các đợt giảm giá đang diễn ra. */
@Service
public class DotGiamGiaPricingService {

    private final DotGiamGiaRepository dotGiamGiaRepository;

    public DotGiamGiaPricingService(DotGiamGiaRepository dotGiamGiaRepository) {
        this.dotGiamGiaRepository = dotGiamGiaRepository;
    }

    public BigDecimal calculateBestUnitDiscount(SanPhamChiTiet variant, BigDecimal unitPrice) {
        if (variant == null || variant.getSanPham() == null || variant.getSanPham().getId() == null
                || unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return findBestCampaign(variant, unitPrice)
                .map(campaign -> calculateDiscountAmount(campaign, unitPrice))
                .orElse(BigDecimal.ZERO);
    }

    public BigDecimal calculateDiscountedPrice(SanPhamChiTiet variant, BigDecimal unitPrice) {
        if (unitPrice == null) {
            return null;
        }
        return unitPrice.subtract(calculateBestUnitDiscount(variant, unitPrice)).max(BigDecimal.ZERO);
    }

    public Optional<DotGiamGia> findBestCampaign(SanPhamChiTiet variant, BigDecimal unitPrice) {
        if (variant == null || variant.getSanPham() == null || variant.getSanPham().getId() == null
                || unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        LocalDateTime now = LocalDateTime.now();
        return dotGiamGiaRepository.findAll().stream()
                .filter(campaign -> isApplicable(campaign, variant, now))
                .max(java.util.Comparator.comparing(campaign -> calculateDiscountAmount(campaign, unitPrice)));
    }

    private boolean isApplicable(DotGiamGia campaign, SanPhamChiTiet variant, LocalDateTime now) {
        return campaign != null
                && campaign.isDangHoatDong()
                && campaign.getGiaTriGiam() != null
                && campaign.getGiaTriGiam().compareTo(BigDecimal.ZERO) > 0
                && campaign.getNgayBatDau() != null
                && campaign.getNgayKetThuc() != null
                && !campaign.getNgayBatDau().isAfter(now)
                && campaign.getNgayKetThuc().isAfter(now)
                && (campaign.getSanPhamChiTiets().isEmpty()
                        ? campaign.getSanPhams().stream().anyMatch(product -> product != null
                                && variant.getSanPham().getId().equals(product.getId()))
                        : campaign.getSanPhamChiTiets().stream().anyMatch(eligible -> eligible != null
                                && variant.getId().equals(eligible.getId())));
    }

    private BigDecimal calculateDiscountAmount(DotGiamGia campaign, BigDecimal unitPrice) {
        BigDecimal amount = "PERCENT".equalsIgnoreCase(campaign.getKieuGiamGia())
                ? unitPrice.multiply(campaign.getGiaTriGiam())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : campaign.getGiaTriGiam();
        return amount.min(unitPrice).max(BigDecimal.ZERO);
    }
}
