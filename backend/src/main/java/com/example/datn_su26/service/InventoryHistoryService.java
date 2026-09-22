package com.example.datn_su26.service;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.entity.LichSuKho;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.LichSuKhoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class InventoryHistoryService {

    private final LichSuKhoRepository lichSuKhoRepository;

    public InventoryHistoryService(LichSuKhoRepository lichSuKhoRepository) {
        this.lichSuKhoRepository = lichSuKhoRepository;
    }

    public void record(SanPhamChiTiet variant, String type, int quantityChange) {
        if (variant == null || quantityChange == 0) {
            return;
        }
        LichSuKho history = new LichSuKho();
        history.setSanPhamChiTiet(variant);
        history.setLoai(type);
        history.setSoLuong(quantityChange);
        history.setNguoiThucHien(resolveActor());
        lichSuKhoRepository.save(history);
    }

    private String resolveActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "Hệ thống";
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof SneakerUserDetails userDetails
                && userDetails.getHoTen() != null && !userDetails.getHoTen().isBlank()) {
            return userDetails.getHoTen();
        }
        return authentication.getName() == null ? "Hệ thống" : authentication.getName();
    }
}
