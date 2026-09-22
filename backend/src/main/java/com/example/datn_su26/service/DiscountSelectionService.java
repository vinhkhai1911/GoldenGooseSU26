package com.example.datn_su26.service;

import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class DiscountSelectionService {

    private final MaGiamGiaRepository maGiamGiaRepository;
    private final HoaDonTotalService hoaDonTotalService;

    public DiscountSelectionService(
            MaGiamGiaRepository maGiamGiaRepository,
            HoaDonTotalService hoaDonTotalService) {
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.hoaDonTotalService = hoaDonTotalService;
    }

    public Optional<MaGiamGia> findBestDiscount(BigDecimal subtotal) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        return findSuggestedDiscounts(subtotal).stream()
                .findFirst();
    }

    public List<MaGiamGia> findSuggestedDiscounts(BigDecimal subtotal) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return List.of();
        }

        return maGiamGiaRepository.findAllNotExpiredByOrderByIdDesc(LocalDateTime.now()).stream()
                .filter(MaGiamGia::isGiamGiaHoaDon)
                .filter(discount -> isUsable(discount, subtotal))
                .sorted(Comparator
                        .comparing((MaGiamGia discount) -> calculateDiscountAmount(discount, subtotal))
                        .thenComparing(MaGiamGia::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .toList();
    }

    public BigDecimal calculateDiscountAmount(MaGiamGia discount, BigDecimal subtotal) {
        return hoaDonTotalService.calculateDiscountAmount(discount, subtotal);
    }

    public boolean isUsable(MaGiamGia discount, BigDecimal subtotal) {
        if (discount == null || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (!discount.isDangHoatDong() || discount.isHetLuot() || discount.getGiaTriGiam() == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        if (discount.getNgayBatDau() != null && discount.getNgayBatDau().isAfter(now)) {
            return false;
        }
        if (discount.getNgayKetThuc() != null && !discount.getNgayKetThuc().isAfter(now)) {
            return false;
        }
        if (discount.getGiaTriToiThieu() != null && subtotal.compareTo(discount.getGiaTriToiThieu()) < 0) {
            return false;
        }
        return calculateDiscountAmount(discount, subtotal).compareTo(BigDecimal.ZERO) > 0;
    }
}
